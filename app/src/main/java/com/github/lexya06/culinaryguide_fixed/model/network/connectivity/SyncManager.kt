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
import com.github.lexya06.culinaryguide_fixed.model.database.repository.CookingStepRepository
import com.github.lexya06.culinaryguide_fixed.model.network.connectivity.observer.ConnectivityObserver
import com.github.lexya06.culinaryguide_fixed.model.network.sync.di.datasource.qualifier.MyBackendSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.forEach

@Singleton
class SyncManager @Inject constructor(
    private val connectivityObserver: ConnectivityObserver,
    private val recipeRepository: RecipeRepository,
    private val ingredientRepository: IngredientRepository,
    private val cookingStepRepository: CookingStepRepository,
    private val imageRepository: ImageRepository,
    @param:MyBackendSource private val remoteDataSource: RemoteDataSource
) {
    private val syncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        syncScope.launch {
            connectivityObserver.observe().collectLatest { status ->
                if (status == ConnectivityObserver.Status.Available) {
                    try { syncNow() } catch (e: Exception) { e.printStackTrace() }
                }
            }
        }
    }

    suspend fun syncNow() = withContext(Dispatchers.IO) {
        try {
            syncDeletions()
            syncIngredients()
            syncRecipes()
            pullRemoteData()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    private suspend fun pullRemoteData() {
        // --- ШАГ 1: Глобальные ингредиенты ---
        val remoteIngredients = remoteDataSource.searchIngredients("")
        remoteIngredients.forEach { remoteIng ->
            val rId = remoteIng.remoteId ?: return@forEach
            var localId = ingredientRepository.getLocalIdByRemoteId(rId)

            if (localId == null && remoteIng.id != 0L) {
                val possibleMatch = ingredientRepository.observeIngredientById(remoteIng.id).firstOrNull()
                if (possibleMatch != null && possibleMatch.remoteId == null) {
                    localId = possibleMatch.id
                }
            }

            if (localId == null) {
                ingredientRepository.saveAndGet(remoteIng.copy(id = 0L, syncStatus = SyncStatus.SYNCED))
            } else {
                val localIng = ingredientRepository.observeIngredientById(localId).firstOrNull()
                if (localIng?.syncStatus == SyncStatus.SYNCED || localIng?.remoteId == null) {
                    ingredientRepository.saveAndGet(remoteIng.copy(id = localId, syncStatus = SyncStatus.SYNCED))
                }
            }
        }

        // --- ШАГ 2: Рецепты ---
        val remoteRecipes = remoteDataSource.searchRecipes("")
        remoteRecipes.forEach { remoteRecipe ->
            val rId = remoteRecipe.remoteId ?: return@forEach
            var localId = recipeRepository.getLocalIdByRemoteId(rId)

            if (localId == null && remoteRecipe.id != 0L) {
                val possibleMatch = recipeRepository.observeFullRecipeById(remoteRecipe.id).firstOrNull()
                if (possibleMatch != null && possibleMatch.remoteId == null) {
                    localId = possibleMatch.id
                }
            }

            val existingLocalRecipe = localId?.let { recipeRepository.observeFullRecipeById(it).firstOrNull() }

            // ИСПРАВЛЕНИЕ: Универсальный маппинг ингредиентов
            val mappedIngredients = remoteRecipe.ingredients.mapIndexed { index, ing ->
                val ingRId = ing.remoteId
                var ingLocalId: Long? = null

                if (ingRId != null) {
                    ingLocalId = ingredientRepository.getLocalIdByRemoteId(ingRId)
                }

                // Пытаемся найти локальный ID, даже если remoteId пришел null
                if (ingLocalId == null && existingLocalRecipe != null) {
                    val possibleMatch = existingLocalRecipe.ingredients.find { it.id == ing.id && ing.id != 0L }
                        ?: existingLocalRecipe.ingredients.getOrNull(index)

                    ingLocalId = possibleMatch?.id
                }

                ing.copy(id = ingLocalId ?: 0L, syncStatus = SyncStatus.SYNCED)
            }

            // ИСПРАВЛЕНИЕ: Универсальный маппинг шагов
            val mappedSteps = remoteRecipe.steps.mapIndexed { index, step ->
                val stepRId = step.remoteId
                var stepLocalId: Long? = null

                if (stepRId != null) {
                    stepLocalId = cookingStepRepository.getLocalIdByRemoteId(stepRId)
                }

                // Пытаемся найти локальный ID, даже если remoteId пришел null
                if (stepLocalId == null && existingLocalRecipe != null) {
                    val possibleMatch = existingLocalRecipe.steps.find { it.id == step.id && step.id != 0L }
                        ?: existingLocalRecipe.steps.getOrNull(index)

                    stepLocalId = possibleMatch?.id
                }

                // Присваиваем найденный ID, чтобы Room обновил существующую запись, а не создал дубликат
                step.copy(id = stepLocalId ?: 0L)
            }

            val recipeToSave = remoteRecipe.copy(
                id = localId ?: 0L,
                ingredients = mappedIngredients,
                steps = mappedSteps,
                syncStatus = SyncStatus.SYNCED
            )

            if (localId == null) {
                recipeRepository.saveFullRecipe(recipeToSave)
            } else {
                if (existingLocalRecipe?.syncStatus == SyncStatus.SYNCED || existingLocalRecipe?.remoteId == null) {
                    recipeRepository.saveFullRecipe(recipeToSave)
                }
            }
        }
    }

    private suspend fun syncDeletions() {
        val recipesToDelete = recipeRepository.getRecipesForSync(SyncStatus.PENDING_DELETE).first()
        recipesToDelete.forEach {
            try {
                if (it.remoteId != null) {
                    if (remoteDataSource.deleteRecipe(it.remoteId)) recipeRepository.deleteById(it.id)
                } else {
                    recipeRepository.deleteById(it.id)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val ingredientsToDelete = ingredientRepository.getIngredientsForSync(SyncStatus.PENDING_DELETE).first()
        ingredientsToDelete.forEach {
            try {
                if (it.remoteId != null) {
                    if (remoteDataSource.deleteIngredient(it.remoteId)) ingredientRepository.deleteById(it.id)
                } else {
                    ingredientRepository.deleteById(it.id)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun syncIngredients() {
        val pending = ingredientRepository.getIngredientsForSync(SyncStatus.PENDING_CREATE).first() +
                ingredientRepository.getIngredientsForSync(SyncStatus.PENDING_UPDATE).first()

        pending.forEach { ing ->
            try {
                val remoteUrl = uploadFile(ing.imagePath)
                if (isUploadError(ing.imagePath, remoteUrl)) return@forEach
                val ingToSync = ing.copy(imagePath = remoteUrl)

                if (ing.syncStatus == SyncStatus.PENDING_CREATE) {
                    val serverId = remoteDataSource.createIngredient(ingToSync)
                    if (serverId != null) ingredientRepository.markAsSynced(ing.id, serverId, remoteUrl)
                } else {
                    val success = remoteDataSource.updateIngredient(ingToSync)
                    if (success) ingredientRepository.markAsSynced(ing.id, ing.remoteId!!, remoteUrl)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun syncRecipes() {
        val pending = recipeRepository.getRecipesForSync(SyncStatus.PENDING_CREATE).first() +
                recipeRepository.getRecipesForSync(SyncStatus.PENDING_UPDATE).first()

        pending.forEach { recipe ->
            try {
                val remoteRecipeUrl = uploadFile(recipe.imagePath)
                if (isUploadError(recipe.imagePath, remoteRecipeUrl)) return@forEach

                val updatedSteps = recipe.steps.map { step ->
                    val stepUrl = uploadFile(step.imagePath)
                    if (isUploadError(step.imagePath, stepUrl)) {
                        return@forEach
                    } else {
                        if (stepUrl != step.imagePath) recipeRepository.updateStepImagePath(step.id, stepUrl)
                        step.copy(imagePath = stepUrl)
                    }
                }

                val finalRecipe = recipe.copy(
                    imagePath = remoteRecipeUrl,
                    steps = updatedSteps,
                    ingredients = recipe.ingredients
                )

                if (recipe.syncStatus == SyncStatus.PENDING_CREATE) {
                    val serverId = remoteDataSource.createRecipe(finalRecipe)
                    if (serverId != null) {
                        recipeRepository.markAsSynced(recipe.id, serverId, remoteRecipeUrl)
                    }
                } else {
                    val success = remoteDataSource.updateRecipe(finalRecipe)
                    if (success) {
                        recipeRepository.markAsSynced(recipe.id, recipe.remoteId!!, remoteRecipeUrl)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun uploadFile(path: String?): String? {
        if (path == null || path.startsWith("http")) return path
        return imageRepository.uploadImageFromUri(path.toUri())
    }

    private fun isUploadError(local: String?, remote: String?) =
        local != null && !local.startsWith("http") && remote == null
}