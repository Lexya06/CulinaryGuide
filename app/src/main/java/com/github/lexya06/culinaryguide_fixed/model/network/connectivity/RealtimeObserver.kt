package com.github.lexya06.culinaryguide_fixed.model.network.connectivity

import com.github.lexya06.culinaryguide_fixed.model.database.mapper.toUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.CookingStepUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.RecipeIngredientXRefUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.repository.CookingStepRepository
import com.github.lexya06.culinaryguide_fixed.model.database.repository.IngredientRepository
import com.github.lexya06.culinaryguide_fixed.model.database.repository.RecipeIngredientXRefRepository
import com.github.lexya06.culinaryguide_fixed.model.database.repository.RecipeRepository
import com.github.lexya06.culinaryguide_fixed.model.network.connectivity.observer.ConnectivityObserver
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.CookingStepDto
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.RecipeIngredientXRefDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.decodeRecord
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.IngredientDto
import com.github.lexya06.culinaryguide_fixed.model.network.sync.supabase.dto.RecipeDto
import io.github.jan.supabase.realtime.RealtimeChannel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@Singleton
class RealtimeObserver @Inject constructor(
    private val supabase: SupabaseClient,
    private val connectivityObserver: ConnectivityObserver,
    private val recipeRepository: RecipeRepository,
    private val ingredientRepository: IngredientRepository,
    private val cookingStepRepository: CookingStepRepository,
    private val recipeIngredientXRefRepository: RecipeIngredientXRefRepository
) {
    private var channel: RealtimeChannel? = null
    private val observerScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        observerScope.launch {
            connectivityObserver.observe().collectLatest { status ->
                if (status == ConnectivityObserver.Status.Available) {
                    connectAndObserve()
                } else {
                    disconnect()
                }
            }
        }
    }

    private suspend fun connectAndObserve() {
        try {
            val isSubscribed = channel?.let { it.status.value == RealtimeChannel.Status.SUBSCRIBED } ?: false
            if (isSubscribed) return

            channel?.let { supabase.realtime.removeChannel(it) }

            supabase.realtime.connect()
            val newChannel = supabase.realtime.channel("public-db-changes")

            newChannel.postgresChangeFlow<PostgresAction>(schema = "public") { table = "ingredients" }
                .onEach { handleIngredientChange(it) }.launchIn(observerScope)

            newChannel.postgresChangeFlow<PostgresAction>(schema = "public") { table = "recipes" }
                .onEach { handleRecipeChange(it) }.launchIn(observerScope)

            newChannel.postgresChangeFlow<PostgresAction>(schema = "public") { table = "cooking_steps" }
                .onEach { handleCookingStepChange(it) }.launchIn(observerScope)

            newChannel.postgresChangeFlow<PostgresAction>(schema = "public") { table = "recipes_m2m_ingredients" }
                .onEach { handleRecipeIngredientXRefChange(it) }.launchIn(observerScope)

            newChannel.subscribe()
            channel = newChannel
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun disconnect() {
        try {
            channel?.let { supabase.realtime.removeChannel(it) }
            channel = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun handleIngredientChange(action: PostgresAction) {
        try {
            when (action) {
                is PostgresAction.Insert, is PostgresAction.Update -> {
                    val dto = action.decodeRecord<IngredientDto>()
                    dto.id?.let { remoteId ->
                        val localId = ingredientRepository.getLocalIdByRemoteId(remoteId)
                        val uiModel = dto.toUiModel(null).copy(id = localId ?: 0L)

                        if (localId == null) ingredientRepository.saveAndGet(uiModel)
                        else ingredientRepository.update(uiModel)
                    }
                }
                is PostgresAction.Delete -> {
                    action.oldRecord["id"]?.toString()?.toLongOrNull()?.let { remoteId ->
                        ingredientRepository.getLocalIdByRemoteId(remoteId)?.let { localId ->
                            ingredientRepository.deleteById(localId)
                        }
                    }
                }
                else -> {}
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun handleRecipeChange(action: PostgresAction) {
        try {
            when (action) {
                is PostgresAction.Insert, is PostgresAction.Update -> {
                    val dto = action.decodeRecord<RecipeDto>()
                    dto.id?.let { remoteId ->
                        val localId = recipeRepository.getLocalIdByRemoteId(remoteId)
                        val uiModel = dto.toUiModel().copy(id = localId ?: 0L)

                        if (localId == null) recipeRepository.saveAndGet(uiModel)
                        else recipeRepository.update(uiModel)
                    }
                }
                is PostgresAction.Delete -> {
                    action.oldRecord["id"]?.toString()?.toLongOrNull()?.let { remoteId ->
                        recipeRepository.getLocalIdByRemoteId(remoteId)?.let { localId ->
                            recipeRepository.deleteById(localId)
                        }
                    }
                }
                else -> {}
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun handleCookingStepChange(action: PostgresAction) {
        try {
            when (action) {
                is PostgresAction.Insert, is PostgresAction.Update -> {
                    val dto = action.decodeRecord<CookingStepDto>()

                    var localRecipeId = recipeRepository.getLocalIdByRemoteId(dto.recipeId)
                    var retries = 0
                    // Ждем до 3 секунд появления родительского рецепта в БД
                    while (localRecipeId == null && retries < 30) {
                        delay(100)
                        localRecipeId = recipeRepository.getLocalIdByRemoteId(dto.recipeId)
                        retries++
                    }

                    if (localRecipeId != null) {
                        val localStepId = cookingStepRepository.getLocalIdByRemoteId(dto.id ?: 0)
                        val uiModel = dto.toUiModel().copy(id = localStepId ?: 0L)
                        cookingStepRepository.upsertWithRecipeId(uiModel, localRecipeId)
                    }
                }
                is PostgresAction.Delete -> {
                    action.oldRecord["id"]?.toString()?.toLongOrNull()?.let { remoteId ->
                        cookingStepRepository.getLocalIdByRemoteId(remoteId)?.let { localId ->
                            val dummyStep = CookingStepUiModel(id = localId, stepNumber = 0, description = "", imagePath = null)
                            cookingStepRepository.delete(dummyStep)
                        }
                    }
                }
                else -> {}
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun handleRecipeIngredientXRefChange(action: PostgresAction) {
        try {
            when (action) {
                is PostgresAction.Insert, is PostgresAction.Update -> {
                    val dto = action.decodeRecord<RecipeIngredientXRefDto>()

                    var localRecipeId = recipeRepository.getLocalIdByRemoteId(dto.recipeId)
                    var localIngredientId = ingredientRepository.getLocalIdByRemoteId(dto.ingredientId)
                    var retries = 0

                    // Ждем до 3 секунд появления родительских сущностей
                    while ((localRecipeId == null || localIngredientId == null) && retries < 30) {
                        delay(100)
                        localRecipeId = recipeRepository.getLocalIdByRemoteId(dto.recipeId)
                        localIngredientId = ingredientRepository.getLocalIdByRemoteId(dto.ingredientId)
                        retries++
                    }

                    if (localRecipeId != null && localIngredientId != null) {
                        val xrefModel = RecipeIngredientXRefUiModel(
                            recipeId = localRecipeId,
                            ingredientId = localIngredientId,
                            amount = dto.amount
                        )
                        recipeIngredientXRefRepository.upsert(xrefModel)
                    }
                }
                is PostgresAction.Delete -> {
                    val remoteRecipeId = action.oldRecord["rec_id"]?.toString()?.toLongOrNull()
                    val remoteIngredientId = action.oldRecord["ingr_id"]?.toString()?.toLongOrNull()

                    if (remoteRecipeId != null && remoteIngredientId != null) {
                        val localRecipeId = recipeRepository.getLocalIdByRemoteId(remoteRecipeId)
                        val localIngredientId = ingredientRepository.getLocalIdByRemoteId(remoteIngredientId)

                        if (localRecipeId != null && localIngredientId != null) {
                            recipeIngredientXRefRepository.unlink(localRecipeId, localIngredientId)
                        }
                    }
                }
                else -> {}
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}