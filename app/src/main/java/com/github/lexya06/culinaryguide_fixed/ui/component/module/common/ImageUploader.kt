package com.github.lexya06.culinaryguide_fixed.ui.component.module.common

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.github.lexya06.culinaryguide_fixed.R
import com.github.lexya06.culinaryguide_fixed.ui.theme.Dimensions

@Composable
fun ImageUploader(
    imageUrl: String?,
    onImageSelected: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    // Сохраняем локальный Uri выбранного фото
    var localUri by remember { mutableStateOf<Uri?>(null) }

    // Это стандартный способ Android 13+ открыть безопасную системную галерею.
    // Нам даже не нужно просить разрешение READ_EXTERNAL_STORAGE!
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                localUri = uri // 1. Сохраняем, чтобы тут же отрисовать на экране
                onImageSelected(uri) // 2. Отдаем наверх во ViewModel (чтобы запустить загрузку на сервер)
            }
        }
    )

    // Если мы только что выбрали фото -> показываем его (localUri).
    // Иначе показываем то, что пришло из БД (imageUrl).
    val displayData = localUri ?: imageUrl

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimensions.imageDefaultHeight)
            .clip(RoundedCornerShape(Dimensions.cornerRadiusMedium))
            .clickable {
                // При клике на этот Box - открываем шторку с фотографиями
                photoPickerLauncher.launch(
                    androidx.activity.result.PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            },
        contentAlignment = Alignment.Center
    ) {
        if (displayData != null) {
            // Библиотека COIL (AsyncImage) невероятно умная.
            // Ты можешь передать в model строку (url) ИЛИ объект Uri.
            // В зависимости от типа данных она сама скачает фото из интернета или достанет из памяти телефона.
            AsyncImage(
                model = displayData,
                contentDescription = stringResource(R.string.image),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Заглушка, если нет ни url, ни локального фото
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = stringResource(R.string.load_image),
                        modifier = Modifier.size(Dimensions.iconSizeExtraLarge),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(Dimensions.paddingSmall))
                    Text(
                        text = stringResource(R.string.click_to_load_image),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}