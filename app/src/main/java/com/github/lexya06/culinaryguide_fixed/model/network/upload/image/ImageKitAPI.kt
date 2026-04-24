package com.github.lexya06.culinaryguide_fixed.model.network.upload.image

import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ImageKitApi {
    @Multipart
    @POST("api/v1/files/upload")
    suspend fun uploadImage(
        @Part file: MultipartBody.Part,
        @Part fileName: MultipartBody.Part
    ): ImageUploadResponse
}