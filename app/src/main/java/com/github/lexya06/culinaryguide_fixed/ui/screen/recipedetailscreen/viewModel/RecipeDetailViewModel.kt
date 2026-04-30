
package com.github.lexya06.culinaryguide_fixed.ui.screen.recipedetailscreen.viewModel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.lexya06.culinaryguide_fixed.app.repository.auth.AuthRepository
import com.github.lexya06.culinaryguide_fixed.model.database.entity.SyncStatus
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.CookingStepUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.IngredientUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.RecipeUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.repository.IngredientRepository
import com.github.lexya06.culinaryguide_fixed.model.database.repository.RecipeRepository
import com.github.lexya06.culinaryguide_fixed.model.network.connectivity.observer.ConnectivityObserver
import com.github.lexya06.culinaryguide_fixed.model.network.upload.image.repository.ImageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@HiltViewModel
class RecipeDetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    @param:ApplicationContext private val context: Context,
    private val recipeRepository: RecipeRepository,
    private val ingredientRepository: IngredientRepository,
    private val imageRepository: ImageRepository,
    private val connectivityObserver: ConnectivityObserver,
    private val authRepository: AuthRepository // Добавлено
) : ViewModel() {

    // Добавлен стейт авторизации
    val isAuthorized: StateFlow<Boolean> = authRepository.getCurrentUser()
        .map { it != null }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    private val _uiState = MutableStateFlow(
        RecipeUiModel(name = "", description = null, portions = 1, time = null, imagePath = null)
    )
    val uiState: StateFlow<RecipeUiModel> = _uiState.asStateFlow()

    private val _portionsInput = MutableStateFlow("1")
    val portionsInput: StateFlow<String> = _portionsInput.asStateFlow()

    private val _ingredientSearchQuery = MutableStateFlow("")
    val ingredientSearchQuery = _ingredientSearchQuery.asStateFlow()

    fun updateIngredientSearchQuery(query: String) {
        _ingredientSearchQuery.value = query
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val allIngredients: StateFlow<List<IngredientUiModel>> = _ingredientSearchQuery
        .flatMapLatest { query ->
            ingredientRepository.observeFilteredAndPagedIngredients(query, true, 50, 0)
        }
        .map { list -> list.filter { it.syncStatus != SyncStatus.PENDING_DELETE } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _localMainImageUri = MutableStateFlow<Uri?>(null)
    val localMainImageUri = _localMainImageUri.asStateFlow()

    private val _stepLocalImages = MutableStateFlow<Map<Int, Uri>>(emptyMap())
    val stepLocalImages = _stepLocalImages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    val isOffline: StateFlow<Boolean> = connectivityObserver.observe()
        .map { it != ConnectivityObserver.Status.Available }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private var isLoaded = false

    fun loadData(recipeId: Long?, remoteRecipe: RecipeUiModel? = null) {
        if (isLoaded) return
        viewModelScope.launch {
            _isLoading.value = true
            if (recipeId != null && recipeId > 0) {
                val dbRecipe = recipeRepository.observeFullRecipeById(recipeId).firstOrNull()
                dbRecipe?.let {
                    _uiState.value = it
                    _portionsInput.value = it.portions.toString()
                }
            } else if (remoteRecipe != null) {
                _uiState.value = remoteRecipe
                _portionsInput.value = remoteRecipe.portions.toString()
            }
            isLoaded = true
            _isLoading.value = false
        }
    }

    fun setPendingIngredientAmount(amount: String) {
        savedStateHandle["pending_amount"] = amount
    }

    fun handleNewlyCreatedIngredient(ingredientId: Long) {
        val pendingAmount = savedStateHandle.get<String>("pending_amount") ?: ""
        if (ingredientId > 0) {
            viewModelScope.launch {
                val newIngredient = ingredientRepository.observeIngredientById(ingredientId)
                    .filterNotNull()
                    .first()
                addIngredientToRecipe(newIngredient, pendingAmount)
                savedStateHandle["pending_amount"] = ""
            }
        }
    }

    fun updateField(name: String, description: String) {
        _uiState.update { it.copy(name = name, description = description) }
    }

    fun updatePortions(input: String) {
        _portionsInput.value = input
        input.toByteOrNull()?.let { byteVal ->
            _uiState.update { it.copy(portions = byteVal) }
        }
    }

    fun updateTime(d: String, h: String, m: String, s: String) {
        val totalSec = (d.toLongOrNull() ?: 0) * 86400 +
                (h.toLongOrNull() ?: 0) * 3600 +
                (m.toLongOrNull() ?: 0) * 60 +
                (s.toLongOrNull() ?: 0)
        _uiState.update { it.copy(time = if (totalSec > 0) totalSec else null) }
    }

    fun setLocalImageUri(uri: Uri?) = _localMainImageUri.update { uri }

    fun setStepLocalImageUri(index: Int, uri: Uri?) {
        _stepLocalImages.update { current ->
            current.toMutableMap().apply { if (uri == null) remove(index) else put(index, uri) }
        }
    }

    fun addStep() {
        _uiState.update { state ->
            val nextNumber = (state.steps.size + 1).toShort()
            val newStep = CookingStepUiModel(id = 0, stepNumber = nextNumber, description = "", imagePath = null)
            state.copy(steps = state.steps + newStep)
        }
    }

    fun removeStep(index: Int) {
        _uiState.update { state ->
            val updatedList = state.steps.toMutableList().apply { removeAt(index) }
            val renumbered = updatedList.mapIndexed { i, step -> step.copy(stepNumber = (i + 1).toShort()) }
            state.copy(steps = renumbered)
        }
        _stepLocalImages.update { it.toMutableMap().apply { remove(index) } }
    }

    fun updateStepDescription(index: Int, text: String) {
        _uiState.update { state ->
            val updated = state.steps.toMutableList()
            if (index in updated.indices) { updated[index] = updated[index].copy(description = text) }
            state.copy(steps = updated)
        }
    }

    fun addIngredientToRecipe(ingredient: IngredientUiModel, amount: String) {
        _uiState.update { it.copy(ingredients = it.ingredients + ingredient.copy(amount = amount)) }
    }

    fun removeIngredientFromRecipe(index: Int) {
        _uiState.update { state ->
            val updated = state.ingredients.toMutableList().apply { removeAt(index) }
            state.copy(ingredients = updated)
        }
    }

    fun saveRecipe(onComplete: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val currentState = _uiState.value
            val mainPath = resolvePath(currentState.imagePath, _localMainImageUri.value)
            val stepsWithPaths = currentState.steps.mapIndexed { index, step ->
                val localUri = _stepLocalImages.value[index]
                step.copy(imagePath = resolvePath(step.imagePath, localUri))
            }
            val existsLocally = currentState.id != 0L && recipeRepository.existsById(currentState.id)
            val status = if (existsLocally) SyncStatus.PENDING_UPDATE else SyncStatus.PENDING_CREATE
            val finalRecipe = currentState.copy(
                portions = _portionsInput.value.toByteOrNull() ?: 1,
                imagePath = mainPath,
                steps = stepsWithPaths,
                syncStatus = status
            )
            recipeRepository.saveFullRecipe(finalRecipe)
            _isLoading.value = false
            onComplete()
        }
    }

    private suspend fun resolvePath(currentPath: String?, localUri: Uri?): String? {
        if (localUri == null) return currentPath
        return if (!isOffline.value) {
            imageRepository.uploadImageFromUri(localUri) ?: currentPath
        } else {
            copyUriToInternalStorage(localUri) ?: currentPath
        }
    }

    private fun copyUriToInternalStorage(uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val fileName = "offline_image_${System.currentTimeMillis()}.jpg"
            val file = File(context.filesDir, fileName)
            val outputStream = FileOutputStream(file)
            inputStream.copyTo(outputStream)
            inputStream.close()
            outputStream.close()
            Uri.fromFile(file).toString()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun addIngredient(id: Long, amount: String) {
        viewModelScope.launch {
            if (!ingredientRepository.existsById(id)) return@launch
            val newIngredient = ingredientRepository.observeIngredientById(id).first()
            addIngredientToRecipe(newIngredient!!.copy(id = id), amount)
        }
    }

    fun clearMainImage() {
        _localMainImageUri.value = null
        _uiState.update { it.copy(imagePath = null) }
    }

    fun clearStepImage(index: Int) {
        setStepLocalImageUri(index, null)
        _uiState.update { state ->
            val updatedSteps = state.steps.toMutableList().apply {
                if (index in indices) { this[index] = this[index].copy(imagePath = null) }
            }
            state.copy(steps = updatedSteps)
        }
    }

    fun updateIngredientAmountInRecipe(index: Int, newAmount: String) {
        _uiState.update { state ->
            val updatedIngredients = state.ingredients.toMutableList()
            if (index in updatedIngredients.indices) {
                updatedIngredients[index] = updatedIngredients[index].copy(amount = newAmount)
            }
            state.copy(ingredients = updatedIngredients)
        }
    }
}