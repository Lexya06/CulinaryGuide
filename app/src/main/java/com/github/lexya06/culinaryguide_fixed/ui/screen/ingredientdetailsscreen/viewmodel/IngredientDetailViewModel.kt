package com.github.lexya06.culinaryguide_fixed.ui.screen.ingredientdetailsscreen.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.lexya06.culinaryguide_fixed.model.database.entity.SyncStatus
import com.github.lexya06.culinaryguide_fixed.model.database.model.ui.IngredientUiModel
import com.github.lexya06.culinaryguide_fixed.model.database.repository.IngredientRepository
import com.github.lexya06.culinaryguide_fixed.model.network.connectivity.observer.ConnectivityObserver
import com.github.lexya06.culinaryguide_fixed.model.network.upload.image.repository.ImageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@HiltViewModel
class IngredientDetailViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val repository: IngredientRepository,
    private val imageRepository: ImageRepository,
    private val connectivityObserver: ConnectivityObserver
) : ViewModel() {

    private val _ingredient = MutableStateFlow(
        IngredientUiModel(
            name = "",
            description = null,
            imagePath = null
        )
    )
    val ingredient: StateFlow<IngredientUiModel> = _ingredient.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _localImageUri = MutableStateFlow<Uri?>(null)
    val localImageUri: StateFlow<Uri?> = _localImageUri.asStateFlow()

    val isOffline: StateFlow<Boolean> = connectivityObserver.observe()
        .map { it != ConnectivityObserver.Status.Available }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    // Используем простой флаг загрузки вместо isFirstLoad
    private var isLoaded = false

    /**
     * One-shot загрузка данных
     */
    fun loadIngredient(id: Long?, remoteIngredient: IngredientUiModel? = null) {
        if (isLoaded) return // Предотвращаем перезагрузку при повороте экрана

        viewModelScope.launch {
            _isLoading.value = true

            if (id != null && id > 0) {
                val dbIngredient = repository.observeIngredientById(id).firstOrNull()
                dbIngredient?.let {
                    _ingredient.value = it.copy(isEditable = true)
                }
            } else if (remoteIngredient != null) {
                _ingredient.value = remoteIngredient.copy(isEditable = true)
            }

            isLoaded = true
            _isLoading.value = false
        }
    }

    // --- Обновление данных только в памяти ---

    fun updateName(name: String) {
        _ingredient.update { it.copy(name = name) }
    }

    fun updateDescription(desc: String) {
        _ingredient.update { it.copy(description = desc) }
    }

    fun setLocalImageUri(uri: Uri?) {
        _localImageUri.value = uri
    }

    // --- Сохранение ---

    fun saveIngredient(onComplete: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true

            val currentDraft = _ingredient.value

            // 1. Резолвим картинку
            val finalImagePath = resolveImagePath(currentDraft.imagePath, _localImageUri.value)

            // 2. ИСПОЛЬЗУЕМ МЕТОД: проверяем реальное наличие в БД
            val existsLocally = currentDraft.id != 0L && repository.existsById(currentDraft.id)

            // Если ингредиент уже есть в БД — это UPDATE. Если нет — CREATE.
            val status = if (existsLocally) SyncStatus.PENDING_UPDATE else SyncStatus.PENDING_CREATE

            // 3. Формируем финальный объект для БД
            val toSave = currentDraft.copy(
                imagePath = finalImagePath,
                syncStatus = status,
                isEditable = true
            )

            // 4. Выполняем операцию в БД
            repository.saveAndGet(toSave)

            _isLoading.value = false
            onComplete()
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

    private suspend fun resolveImagePath(currentPath: String?, localUri: Uri?): String? {
        if (localUri == null) return currentPath

        return if (!isOffline.value) {
            // Если есть интернет — грузим на сервер и получаем ссылку
            imageRepository.uploadImageFromUri(localUri) ?: currentPath
        } else {
            // МЫ В ОФФЛАЙНЕ! Копируем картинку к себе в приложение
            copyUriToInternalStorage(localUri) ?: currentPath
        }
    }
}