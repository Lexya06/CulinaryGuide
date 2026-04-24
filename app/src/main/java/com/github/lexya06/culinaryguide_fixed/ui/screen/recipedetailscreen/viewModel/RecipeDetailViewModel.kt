
package com.github.lexya06.culinaryguide_fixed.ui.screen.recipedetailscreen.viewModel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@HiltViewModel
class RecipeDetailViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val recipeRepository: RecipeRepository,
    private val ingredientRepository: IngredientRepository,
    private val imageRepository: ImageRepository,
    private val connectivityObserver: ConnectivityObserver
) : ViewModel() {

    // Теперь инициализируем правильно, передавая все обязательные параметры
    private val _uiState = MutableStateFlow(
        RecipeUiModel(
            name = "",
            description = null,
            portions = 1, // Начальное значение
            time = null,
            imagePath = null
        )
    )
    val uiState: StateFlow<RecipeUiModel> = _uiState.asStateFlow()

    // Отдельный поток для строки ввода порций (чтобы можно было стереть всё в TextField)
    private val _portionsInput = MutableStateFlow("1")
    val portionsInput: StateFlow<String> = _portionsInput.asStateFlow()

    private val _allIngredients = MutableStateFlow<List<IngredientUiModel>>(emptyList())
    val allIngredients: StateFlow<List<IngredientUiModel>> = _allIngredients.asStateFlow()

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

            // Загружаем ингредиенты для подсказок
            ingredientRepository.observeVisibleIngredients().take(1).collect { list ->
                _allIngredients.value = list.filter { it.syncStatus != SyncStatus.PENDING_DELETE }
            }

            if (recipeId != null && recipeId > 0) {
                // Берем данные из БД один раз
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

    // --- Обновление полей ---

    fun updateField(name: String, description: String) {
        _uiState.update { it.copy(name = name, description = description) }
    }

    fun updatePortions(input: String) {
        _portionsInput.value = input
        // В модель пишем только если это реально число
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

    // --- Изображения ---

    fun setLocalImageUri(uri: Uri?) = _localMainImageUri.update { uri }

    fun setStepLocalImageUri(index: Int, uri: Uri?) {
        _stepLocalImages.update { current ->
            current.toMutableMap().apply { if (uri == null) remove(index) else put(index, uri) }
        }
    }

    // --- Шаги (Исправлено!) ---

    fun addStep() {
        _uiState.update { state ->
            val nextNumber = (state.steps.size + 1).toShort()
            // Теперь создаем объект CookingStepUiModel со всеми параметрами
            val newStep = CookingStepUiModel(
                id = 0,
                stepNumber = nextNumber,
                description = "",
                imagePath = null
            )
            state.copy(steps = state.steps + newStep)
        }
    }

    fun removeStep(index: Int) {
        _uiState.update { state ->
            val updatedList = state.steps.toMutableList().apply { removeAt(index) }
            // Пересчитываем номера шагов
            val renumbered = updatedList.mapIndexed { i, step ->
                step.copy(stepNumber = (i + 1).toShort())
            }
            state.copy(steps = renumbered)
        }
        // Удаляем временную картинку для этого шага, если была
        _stepLocalImages.update { it.toMutableMap().apply { remove(index) } }
    }

    fun updateStepDescription(index: Int, text: String) {
        _uiState.update { state ->
            val updated = state.steps.toMutableList()
            if (index in updated.indices) {
                updated[index] = updated[index].copy(description = text)
            }
            state.copy(steps = updated)
        }
    }

    // --- Ингредиенты ---

    fun addIngredientToRecipe(ingredient: IngredientUiModel, amount: String) {
        _uiState.update { it.copy(ingredients = it.ingredients + ingredient.copy(amount = amount)) }
    }

    fun removeIngredientFromRecipe(index: Int) {
        _uiState.update { state ->
            val updated = state.ingredients.toMutableList().apply { removeAt(index) }
            state.copy(ingredients = updated)
        }
    }

    // --- Сохранение ---

    // --- Сохранение ---
    fun saveRecipe(onComplete: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val currentState = _uiState.value

            // 1. Загружаем изображения
            val mainPath = resolvePath(currentState.imagePath, _localMainImageUri.value)
            val stepsWithPaths = currentState.steps.mapIndexed { index, step ->
                val localUri = _stepLocalImages.value[index]
                step.copy(imagePath = resolvePath(step.imagePath, localUri))
            }

            // 2. ИСПОЛЬЗУЕМ ВАШ МЕТОД: проверяем реальное наличие в БД
            val existsLocally = currentState.id != 0L && recipeRepository.existsById(currentState.id)

            // Если рецепт уже есть в БД — это UPDATE. Если нет — CREATE.
            val status = if (existsLocally) SyncStatus.PENDING_UPDATE else SyncStatus.PENDING_CREATE

            // 3. Собираем и сохраняем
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
            // Если есть интернет — грузим на сервер и получаем ссылку
            imageRepository.uploadImageFromUri(localUri) ?: currentPath
        } else {
            // МЫ В ОФФЛАЙНЕ! Копируем картинку к себе в приложение
            copyUriToInternalStorage(localUri) ?: currentPath
        }
    }

    /**
     * Берет временную картинку из галереи и сохраняет ее копию
     * в защищенную папку файлов приложения (навсегда).
     */
    private fun copyUriToInternalStorage(uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            // Создаем уникальное имя файла
            val fileName = "offline_image_${System.currentTimeMillis()}.jpg"
            // Кладем в папку files нашего приложения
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

    // 1. Метод для создания ингредиента из модалки
    fun createAndAddIngredient(name: String, description: String, amount: String) {
        viewModelScope.launch {

            val newIngredient = IngredientUiModel(name = name, description = description, imagePath = null, syncStatus = SyncStatus.PENDING_CREATE)

            // Сохраняем в БД и получаем ID
            val id = ingredientRepository.insert(newIngredient)

            // Сразу добавляем в список рецепта
            addIngredientToRecipe(newIngredient.copy(id = id), amount)
        }
    }

    // 2. Метод для полного удаления главной картинки
    fun clearMainImage() {
        _localMainImageUri.value = null
        _uiState.update { it.copy(imagePath = null) }
    }

    // 3. Метод для удаления картинки у шага
    fun clearStepImage(index: Int) {
        setStepLocalImageUri(index, null)
        _uiState.update { state ->
            val updatedSteps = state.steps.toMutableList().apply {
                if (index in indices) {
                    this[index] = this[index].copy(imagePath = null)
                }
            }
            state.copy(steps = updatedSteps)
        }
    }

    fun updateIngredientAmountInRecipe(index: Int, newAmount: String) {
        _uiState.update { state ->
            val updatedIngredients = state.ingredients.toMutableList()
            // Проверка на всякий случай, чтобы не словить краш
            if (index in updatedIngredients.indices) {
                updatedIngredients[index] = updatedIngredients[index].copy(amount = newAmount)
            }
            state.copy(ingredients = updatedIngredients)
        }
    }
}