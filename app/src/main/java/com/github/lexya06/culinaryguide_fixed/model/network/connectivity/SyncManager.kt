package com.github.lexya06.culinaryguide_fixed.model.network.connectivity

import android.net.Uri
import com.github.lexya06.culinaryguide_fixed.model.database.entity.SyncStatus
import com.github.lexya06.culinaryguide_fixed.model.database.repository.IngredientRepository
import com.github.lexya06.culinaryguide_fixed.model.database.repository.RecipeRepository
import com.github.lexya06.culinaryguide_fixed.model.network.sync.datasource.RemoteDataSource
import com.github.lexya06.culinaryguide_fixed.model.network.sync.di.datasource.qualifier.SpoonacularSource
import com.github.lexya06.culinaryguide_fixed.model.network.upload.image.repository.ImageRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.net.toUri
import com.github.lexya06.culinaryguide_fixed.model.network.connectivity.observer.ConnectivityObserver
import com.github.lexya06.culinaryguide_fixed.model.network.sync.di.datasource.qualifier.MyBackendSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.forEach

@Singleton
class SyncManager @Inject constructor(
    private val connectivityObserver: ConnectivityObserver,
    private val recipeRepository: RecipeRepository,
    private val ingredientRepository: IngredientRepository,
    private val imageRepository: ImageRepository,
    @param:MyBackendSource private val remoteDataSource: RemoteDataSource
) {
    private val syncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    suspend fun syncNow() = withContext(Dispatchers.IO) {
        val status = connectivityObserver.observe().first()
        if (status == ConnectivityObserver.Status.Available) {
            syncDeletions()
            syncIngredients()
            syncRecipes()
        }
    }

    private suspend fun syncDeletions() {
        val recipesToDelete = recipeRepository.getRecipesForSync(SyncStatus.PENDING_DELETE).first()
        recipesToDelete.forEach {
            if (remoteDataSource.deleteRecipe(it.id)) recipeRepository.hardDeleteLocally(it.id)
        }

        val ingredientsToDelete = ingredientRepository.getIngredientsForSync(SyncStatus.PENDING_DELETE).first()
        ingredientsToDelete.forEach {
            if (remoteDataSource.deleteIngredient(it.id)) ingredientRepository.hardDeleteLocally(it.id)
        }
    }

    private suspend fun syncIngredients() {
        val pendingCreate = ingredientRepository.getIngredientsForSync(SyncStatus.PENDING_CREATE).first()
        val pendingUpdate = ingredientRepository.getIngredientsForSync(SyncStatus.PENDING_UPDATE).first()
        val pending = pendingCreate + pendingUpdate

        pending.forEach { ing ->
            val remoteUrl = uploadFile(ing.imagePath)
            if (isUploadError(ing.imagePath, remoteUrl)) return@forEach

            val success = if (ing.syncStatus == SyncStatus.PENDING_CREATE)
                remoteDataSource.createIngredient(ing.copy(imagePath = remoteUrl))
            else remoteDataSource.updateIngredient(ing.copy(imagePath = remoteUrl))

            if (success) ingredientRepository.markAsSynced(ing.id, remoteUrl)
        }
    }

    private suspend fun syncRecipes() {
        val pendingCreate = recipeRepository.getRecipesForSync(SyncStatus.PENDING_CREATE).first()
        val pendingUpdate = recipeRepository.getRecipesForSync(SyncStatus.PENDING_UPDATE).first()
        val pending = pendingCreate + pendingUpdate

        pending.forEach { recipe ->
            val remoteRecipeUrl = uploadFile(recipe.imagePath)
            if (isUploadError(recipe.imagePath, remoteRecipeUrl)) return@forEach

            var stepsSuccess = true
            val updatedSteps = recipe.steps.map { step ->
                val stepUrl = uploadFile(step.imagePath)
                if (isUploadError(step.imagePath, stepUrl)) {
                    stepsSuccess = false
                    step
                } else {
                    if (stepUrl != step.imagePath) recipeRepository.updateStepImagePath(step.id, stepUrl)
                    step.copy(imagePath = stepUrl)
                }
            }

            if (!stepsSuccess) return@forEach

            val finalRecipe = recipe.copy(imagePath = remoteRecipeUrl, steps = updatedSteps)
            val success = if (recipe.syncStatus == SyncStatus.PENDING_CREATE)
                remoteDataSource.createRecipe(finalRecipe)
            else remoteDataSource.updateRecipe(finalRecipe)

            if (success) recipeRepository.markAsSynced(recipe.id, remoteRecipeUrl)
        }
    }

    private suspend fun uploadFile(path: String?): String? {
        if (path == null || path.startsWith("http")) return path
        return imageRepository.uploadImageFromUri(path.toUri())
    }

    private fun isUploadError(local: String?, remote: String?) =
        local != null && !local.startsWith("http") && remote == null
}