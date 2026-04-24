package com.github.lexya06.culinaryguide_fixed.model.network.upload.image.module

import com.github.lexya06.culinaryguide_fixed.model.network.upload.image.ImageKitApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Credentials
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ImageKitModule {

    private const val IMAGEKIT_PRIVATE_KEY = "private_uioZKmh3R1rKMtrI5Rsn7fiQVUs="

    @Provides
    @Singleton
    @Named("ImageKitClient") // Уникальная метка для этого OkHttpClient!
    fun provideImageKitOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor { chain ->
                val credential = Credentials.basic(IMAGEKIT_PRIVATE_KEY, "")
                val request = chain.request().newBuilder()
                    .header("Authorization", credential)
                    .build()
                chain.proceed(request)
            }
            .build()
    }
    @Provides
    @Singleton
    fun provideImageKitApi(
        @Named("ImageKitClient") okHttpClient: OkHttpClient
    ): ImageKitApi {
        return Retrofit.Builder()
            .baseUrl("https://upload.imagekit.io/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ImageKitApi::class.java)
    }
}