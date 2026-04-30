package com.github.lexya06.culinaryguide_fixed.app.repository.auth

import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun getCurrentUser(): Flow<String?>
    suspend fun signUp(email: String, password: String): Result<Unit>
    suspend fun signIn(email: String, password: String): Result<Unit>

    // Обновленный метод
    suspend fun sendOtpCode(email: String, isSignUp: Boolean): Result<Unit>

    suspend fun verifyCode(email: String, code: String, isSignUp: Boolean): Result<Unit>
    suspend fun resetPassword(email: String): Result<Unit>
    suspend fun signOut(): Result<Unit>
}