package com.github.lexya06.culinaryguide_fixed.model.network.upload.image.repository

import android.content.Context
import android.net.Uri
import com.github.lexya06.culinaryguide_fixed.model.network.upload.image.ImageKitApi
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageRepository @Inject constructor(
    private val imageKitApi: ImageKitApi,
    @param:ApplicationContext private val context: Context
) {

    suspend fun uploadImageFromUri(uri: Uri): String? {

        return withContext(Dispatchers.IO) {
            try {

                val inputStream = context.contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes() ?: return@withContext null
                inputStream.close()

                val fileName = "img_${UUID.randomUUID()}.jpg"


                val requestBody = bytes.toRequestBody("image/*".toMediaTypeOrNull())

                val filePart = MultipartBody.Part.createFormData("file", fileName, requestBody)
                val fileNamePart = MultipartBody.Part.createFormData("fileName", fileName)

                val response = imageKitApi.uploadImage(filePart, fileNamePart)

                response.url
            } catch (e: Exception) {

                e.printStackTrace()
                null
            }
        }
    }
}