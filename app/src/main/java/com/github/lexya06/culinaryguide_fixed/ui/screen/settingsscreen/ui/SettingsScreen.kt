package com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.ui

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import com.github.lexya06.culinaryguide_fixed.R
import com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.ui.component.AuthCard
import com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.ui.component.SettingDropdownCard
import com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.ui.component.UserProfileCard
import com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.viewmodel.auth.AuthViewModel
import com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.viewmodel.notification.NotificationInterval
import com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.viewmodel.language.LanguageSigns
import com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.viewmodel.language.LanguageViewModel
import com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.viewmodel.notification.NotificationViewModel
import com.github.lexya06.culinaryguide_fixed.ui.theme.Dimensions
import com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.viewmodel.theme.ThemeSigns
import com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.viewmodel.theme.ThemeViewModel

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    themeViewModel: ThemeViewModel = hiltViewModel(),
    languageViewModel: LanguageViewModel = hiltViewModel(),
    notificationViewModel: NotificationViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val themeValue by themeViewModel.dataValue.collectAsState()
    val languageValue by languageViewModel.dataValue.collectAsState()
    val notificationInterval by notificationViewModel.dataValue.collectAsState()

    val currentUserEmail by authViewModel.currentUser.collectAsState()
    val isLoading by authViewModel.isLoading.collectAsState()
    val authError by authViewModel.errorMessage.collectAsState()
    val isNetworkAvailable by authViewModel.isNetworkAvailable.collectAsState()

    val context = LocalContext.current
    val scrollState = rememberScrollState()

    LaunchedEffect(authError) {
        authError?.let { errorMsg ->
            val isUserNotFound = errorMsg.contains("USER_NOT_FOUND", ignoreCase = true)
            val isAlreadyRegistered = errorMsg.contains("ALREADY_REGISTERED", ignoreCase = true)

            if (!isUserNotFound && !isAlreadyRegistered) {
                Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                authViewModel.clearError()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(Dimensions.paddingMedium),
        verticalArrangement = Arrangement.spacedBy(Dimensions.paddingMedium)
    ) {
        Text(
            text = stringResource(R.string.settings),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = Dimensions.paddingSmall)
        )

        if (currentUserEmail != null) {
            UserProfileCard(
                email = currentUserEmail!!,
                onSignOut = {
                    if (isNetworkAvailable) authViewModel.signOut()
                }
            )
            if (!isNetworkAvailable)
                Text(stringResource(R.string.no_network_for_logout), color = MaterialTheme.colorScheme.error)
        } else {
            AuthCard(
                isLoading = isLoading,
                isNetworkAvailable = isNetworkAvailable,
                authError = authError,
                onClearError = { authViewModel.clearError() },
                onSendOtp = { email, isSignUp -> authViewModel.sendOtp(email, isSignUp) },
                onVerifyOtp = { email, code, isSignUp -> authViewModel.verifyOtp(email, code, isSignUp) }
            )
        }

        Spacer(modifier = Modifier.height(Dimensions.paddingSmall))

        SettingDropdownCard(
            icon = Icons.Default.DarkMode,
            title = stringResource(R.string.toggle_theme),
            options = ThemeSigns.getMeansByOrdinal().map { stringResource(it) },
            selectedIndex = ThemeSigns.fromLogic(themeValue).ordinal,
            onOptionSelected = { index ->
                themeViewModel.toggleTheme(ThemeSigns.entries[index])
            }
        )

        SettingDropdownCard(
            icon = Icons.Default.Language,
            title = stringResource(R.string.language),
            options = LanguageSigns.getMeansByOrdinal().map { stringResource(it) },
            selectedIndex = LanguageSigns.fromString(languageValue).ordinal,
            onOptionSelected = { index ->
                languageViewModel.setLanguage(LanguageSigns.entries[index])
            }
        )

        val permissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (!isGranted) notificationViewModel.setInterval(NotificationInterval.OFF)
        }

        SettingDropdownCard(
            icon = Icons.Default.Notifications,
            title = stringResource(R.string.notifications),
            options = NotificationInterval.getMeansByOrdinal().map { stringResource(it) },
            selectedIndex = NotificationInterval.fromInterval(notificationInterval).ordinal,
            onOptionSelected = { index ->
                val selectedInterval = NotificationInterval.entries[index]
                if (selectedInterval != NotificationInterval.OFF && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                notificationViewModel.setInterval(selectedInterval)
            }
        )
    }
}