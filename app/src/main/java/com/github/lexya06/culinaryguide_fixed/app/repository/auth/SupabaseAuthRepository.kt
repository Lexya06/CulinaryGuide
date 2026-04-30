package com.github.lexya06.culinaryguide_fixed.app.repository.auth

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.OtpType
import io.github.jan.supabase.gotrue.SessionStatus
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.gotrue.providers.builtin.OTP
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

class SupabaseAuthRepository @Inject constructor(
    private val supabaseClient: SupabaseClient
) : AuthRepository {

    override fun getCurrentUser(): Flow<String?> {
        return supabaseClient.auth.sessionStatus.map { status ->
            when (status) {
                is SessionStatus.Authenticated -> status.session.user?.email
                else -> null
            }
        }
    }

    override suspend fun signUp(email: String, password: String): Result<Unit> {
        return try {
            supabaseClient.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signIn(email: String, password: String): Result<Unit> {
        return try {
            supabaseClient.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun sendOtpCode(email: String, isSignUp: Boolean): Result<Unit> {
        return try {
            // 1. Сначала просто проверяем, есть ли такой юзер в базе (БЕЗ ОТПРАВКИ ПИСЕМ)
            val isRegistered: Boolean = supabaseClient.postgrest.rpc(
                function = "check_user_exists",
                parameters = mapOf("email_input" to email)
            ).decodeAs()

            if (isSignUp) {
                // --- ЛОГИКА РЕГИСТРАЦИИ ---
                if (isRegistered) {
                    // Если почта уже есть - СТОП. Ничего не отправляем.
                    return Result.failure(Exception("ALREADY_REGISTERED"))
                }

                // Если почты нет - регистрируем. Уйдет шаблон "Confirm Your Signup"
                val dummyPassword = java.util.UUID.randomUUID().toString()
                supabaseClient.auth.signUpWith(io.github.jan.supabase.gotrue.providers.builtin.Email) {
                    this.email = email
                    this.password = dummyPassword
                }
            } else {
                // --- ЛОГИКА ВХОДА ---
                if (!isRegistered) {
                    // Если юзера нет - СТОП. Нечего подтверждать.
                    return Result.failure(Exception("USER_NOT_FOUND"))
                }

                // Юзер есть - отправляем код входа. Уйдет шаблон "Magic Link"
                supabaseClient.auth.signInWith(OTP) {
                    this.email = email
                    this.createUser = false
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            println("Supabase Auth Error: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun verifyCode(email: String, code: String, isSignUp: Boolean): Result<Unit> {
        return try {
            // Теперь типы токенов строго разделены в зависимости от потока
            val optType = if (isSignUp) OtpType.Email.SIGNUP else OtpType.Email.MAGIC_LINK

            // 1. Проверяем код
            supabaseClient.auth.verifyEmailOtp(
                type = optType,
                email = email,
                token = code
            )

            // 2. Сбрасываем авто-сессию при регистрации, чтобы заставить войти вручную
            if (isSignUp) {
                supabaseClient.auth.signOut()
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            supabaseClient.auth.resetPasswordForEmail(email)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signOut(): Result<Unit> {
        return try {
            supabaseClient.auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}