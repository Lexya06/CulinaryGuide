package com.github.lexya06.culinaryguide_fixed.app.module

import com.github.lexya06.culinaryguide_fixed.app.repository.auth.AuthRepository
import com.github.lexya06.culinaryguide_fixed.app.repository.auth.SupabaseAuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        supabaseAuthRepository: SupabaseAuthRepository
    ): AuthRepository

}