package com.github.lexya06.culinaryguide_fixed.model.network.sync.spoonacular

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SpoonacularModule {

    // ВАШ API КЛЮЧ ОТ APILAYER
    private const val APILAYER_API_KEY = "i1SBYffQgqNxgyugd7ZJ12wYCO3GE4ou"

    @Provides
    @Singleton
    fun provideSpoonacularApi(): SpoonacularApi {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor { chain ->
                val original = chain.request()
                val request = original.newBuilder()
                    // КЛЮЧ В ЗАГОЛОВКЕ для APILayer
                    .header("apikey", APILAYER_API_KEY)
                    .build()
                chain.proceed(request)
            }
            .build()

        return Retrofit.Builder()
            // ПРАВИЛЬНЫЙ URL для APILayer
            .baseUrl("https://api.apilayer.com/spoonacular/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SpoonacularApi::class.java)
    }
}