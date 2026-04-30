package com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.ui.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.github.lexya06.culinaryguide_fixed.R
import com.github.lexya06.culinaryguide_fixed.ui.theme.Dimensions
import kotlinx.coroutines.delay

private enum class PendingStep { NONE, SENDING_OTP, VERIFYING }

@Composable
fun AuthCard(
    isLoading: Boolean,
    isNetworkAvailable: Boolean,
    authError: String?,
    onClearError: () -> Unit,
    onSendOtp: (String, Boolean) -> Unit,
    onVerifyOtp: (String, String, Boolean) -> Unit
) {
    var mode by remember { mutableStateOf(AuthMode.LOGIN) }
    var email by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var timerSeconds by remember { mutableIntStateOf(0) }

    var currentStep by remember { mutableStateOf(PendingStep.NONE) }

    val isSignUpMode = mode == AuthMode.REGISTER || mode == AuthMode.VERIFY_REGISTER

    LaunchedEffect(timerSeconds) {
        if (timerSeconds > 0) {
            delay(1000L)
            timerSeconds--
        }
    }

    // Реакция на завершение загрузки
    LaunchedEffect(isLoading, authError) {
        if (!isLoading) {
            if (authError == null) {
                // Если ошибок нет, переключаем экраны согласно текущему шагу
                when (currentStep) {
                    PendingStep.SENDING_OTP -> {
                        mode = if (isSignUpMode) AuthMode.VERIFY_REGISTER else AuthMode.VERIFY_LOGIN
                        timerSeconds = 60
                    }
                    PendingStep.VERIFYING -> {
                        if (isSignUpMode) mode = AuthMode.REGISTRATION_SUCCESS
                    }
                    else -> {}
                }
            }
            currentStep = PendingStep.NONE // Сбрасываем шаг
        }
    }

    Card(
        shape = RoundedCornerShape(Dimensions.cornerRadiusMedium),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(Dimensions.paddingMedium),
            verticalArrangement = Arrangement.spacedBy(Dimensions.paddingSmall)
        ) {

            if (mode == AuthMode.LOGIN || mode == AuthMode.REGISTER) {
                SecondaryTabRow(
                    selectedTabIndex = if (mode == AuthMode.LOGIN) 0 else 1,
                    containerColor = Color.Transparent
                ) {
                    Tab(
                        selected = mode == AuthMode.LOGIN,
                        onClick = { onClearError(); mode = AuthMode.LOGIN },
                        text = { Text(stringResource(R.string.login)) }
                    )
                    Tab(
                        selected = mode == AuthMode.REGISTER,
                        onClick = { onClearError(); mode = AuthMode.REGISTER },
                        text = { Text(stringResource(R.string.registration)) }
                    )
                }
            } else {
                val title = when(mode) {
                    AuthMode.VERIFY_LOGIN -> stringResource(R.string.login_email_code)
                    AuthMode.VERIFY_REGISTER -> stringResource(R.string.registration_code)
                    AuthMode.REGISTRATION_SUCCESS -> stringResource(R.string.email_confirmed)
                    else -> ""
                }
                if (title.isNotEmpty()) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }

            if (!isNetworkAvailable) {
                Text(stringResource(R.string.no_network_connection), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            } else if (authError != null) {
                val errorMessage = when {
                    authError.contains("ALREADY_REGISTERED") -> stringResource(R.string.email_already_taken)
                    authError.contains("USER_NOT_FOUND") -> stringResource(R.string.user_not_found)

                    else -> authError
                }
                Text(errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            }

            AnimatedContent(targetState = mode) { currentMode ->
                when (currentMode) {
                    AuthMode.LOGIN, AuthMode.REGISTER -> {
                        AuthInputEmail(
                            email = email,
                            onEmailChange = { email = it; onClearError() },
                            isLoading = isLoading,
                            onSend = {
                                onClearError()
                                currentStep = PendingStep.SENDING_OTP
                                onSendOtp(email, mode == AuthMode.REGISTER)
                            }
                        )
                    }

                    AuthMode.VERIFY_LOGIN, AuthMode.VERIFY_REGISTER -> {
                        AuthInputOtp(
                            otp = otpCode,
                            onOtpChange = { if (it.length <= 6) otpCode = it; onClearError() },
                            timer = timerSeconds,
                            isLoading = isLoading,
                            onVerify = {
                                onClearError()
                                currentStep = PendingStep.VERIFYING
                                onVerifyOtp(email, otpCode, mode == AuthMode.VERIFY_REGISTER)
                            },
                            onResend = {
                                onClearError()
                                currentStep = PendingStep.SENDING_OTP
                                onSendOtp(email, isSignUpMode)
                            },
                            onBack = { mode = if (isSignUpMode) AuthMode.REGISTER else AuthMode.LOGIN }
                        )
                    }

                    AuthMode.REGISTRATION_SUCCESS -> {
                        RegistrationSuccessContent {
                            mode = AuthMode.LOGIN
                            otpCode = ""
                            onClearError()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthInputEmail(email: String, onEmailChange: (String) -> Unit, isLoading: Boolean, onSend: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text(stringResource(R.string.email)) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true
        )
        Button(
            onClick = onSend,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading && email.contains("@") && email.length < 255
        ) {
            Text(if (isLoading) stringResource(R.string.requesting) else stringResource(R.string.get_code))
        }
    }
}

@Composable
private fun AuthInputOtp(otp: String, onOtpChange: (String) -> Unit, timer: Int, isLoading: Boolean, onVerify: () -> Unit, onResend: () -> Unit, onBack: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = otp,
            onValueChange = onOtpChange,
            label = { Text(stringResource(R.string.confirmation_code)) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            if (timer > 0) Text(stringResource(R.string.resend_after, timer, "с"), style = MaterialTheme.typography.bodySmall)
            else TextButton(onClick = onResend, enabled = !isLoading) { Text(stringResource(R.string.resend)) }
        }
        Button(onClick = onVerify, modifier = Modifier.fillMaxWidth(), enabled = !isLoading && otp.length == 6) {
            Text(if (isLoading) stringResource(R.string.verifying) else stringResource(R.string.sign_in))
        }
        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.change_email)) }
    }
}

@Composable
private fun RegistrationSuccessContent(onGoToLogin: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(stringResource(R.string.registration_success_title), color = Color.Green, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.registration_success_subtitle), style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onGoToLogin, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.to_authorization)) }
    }
}