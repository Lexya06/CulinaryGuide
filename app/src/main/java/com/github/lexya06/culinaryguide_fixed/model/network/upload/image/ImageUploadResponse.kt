package com.github.lexya06.culinaryguide_fixed.model.network.upload.image
import com.google.gson.annotations.SerializedName

data class ImageUploadResponse(
    // Уникальный идентификатор файла в базе ImageKit
    @SerializedName("fileId") val fileId: String,

    // Имя файла (сгенерированное нами или присвоенное сервером)
    @SerializedName("name") val name: String,

    // Размер файла в байтах
    @SerializedName("size") val size: Int,

    // Путь к файлу внутри твоего хранилища ImageKit (например, "/test-image.jpg")
    @SerializedName("filePath") val filePath: String,

    // Прямая публичная ссылка на загруженную картинку (именно её мы сохраняем в БД!)
    @SerializedName("url") val url: String,

    // Тип загруженного файла (в нашем случае всегда будет "image")
    @SerializedName("fileType") val fileType: String,

    // Высота картинки в пикселях
    @SerializedName("height") val height: Int,

    // Ширина картинки в пикселях
    @SerializedName("width") val width: Int,

    // EXIF-ориентация изображения (информация о том, как была повернута камера)
    @SerializedName("orientation") val orientation: Int,

    // Ссылка на автоматически сгенерированную миниатюру картинки (удобно для списков)
    @SerializedName("thumbnailUrl") val thumbnailUrl: String,

    // Информация о версии файла (ImageKit поддерживает версионирование файлов с одинаковыми именами)
    @SerializedName("versionInfo") val versionInfo: VersionInfo?
)