package com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.ui

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.ui.component.SettingDropdownCard
import com.github.lexya06.culinaryguide_fixed.ui.settings.viewmodel.notification.NotificationInterval
import com.github.lexya06.culinaryguide_fixed.ui.settings.viewmodel.language.LanguageSigns
import com.github.lexya06.culinaryguide_fixed.ui.settings.viewmodel.language.LanguageViewModel
import com.github.lexya06.culinaryguide_fixed.ui.settings.viewmodel.notification.NotificationViewModel
import com.github.lexya06.culinaryguide_fixed.ui.theme.Dimensions
import com.github.lexya06.culinaryguide_fixed.ui.settings.viewmodel.theme.ThemeSigns
import com.github.lexya06.culinaryguide_fixed.ui.settings.viewmodel.theme.ThemeViewModel

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    themeViewModel: ThemeViewModel = hiltViewModel(),
    languageViewModel: LanguageViewModel = hiltViewModel(),
    notificationViewModel: NotificationViewModel = hiltViewModel() // <-- 1. Подключили новую ViewModel
) {
    val themeValue by themeViewModel.dataValue.collectAsState()
    val languageValue by languageViewModel.dataValue.collectAsState()
    val notificationInterval by notificationViewModel.dataValue.collectAsState()
    var showNotifDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            showNotifDialog = true
            notificationViewModel.setInterval(NotificationInterval.OFF)
        }
    }
    if (showNotifDialog) {
        AlertDialog(
            onDismissRequest = { showNotifDialog = false },
            text = { Text(stringResource(R.string.notif_disabled)) },
            confirmButton = {
                TextButton(onClick = { showNotifDialog = false }) {
                    Text(stringResource(R.string.ok))
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Dimensions.paddingMedium),
        verticalArrangement = Arrangement.spacedBy(Dimensions.paddingMedium)
    ) {
        Text(
            text = stringResource(R.string.settings),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = Dimensions.paddingSmall)
        )

        SettingDropdownCard(
            icon = Icons.Default.DarkMode,
            title = stringResource(R.string.toggle_theme),
            options = ThemeSigns.getMeansByOrdinal().map { stringResource(it) },
            selectedIndex = ThemeSigns.fromLogic(themeValue).ordinal,
            onOptionSelected = { index ->
                val selectedTheme = ThemeSigns.entries[index]
                themeViewModel.toggleTheme(selectedTheme)
            }
        )

        SettingDropdownCard(
            icon = Icons.Default.Language,
            title = stringResource(R.string.language),
            options = LanguageSigns.getMeansByOrdinal().map { stringResource(it) },
            selectedIndex = LanguageSigns.fromString(languageValue).ordinal,
            onOptionSelected = { index ->
                val selectedLang = LanguageSigns.entries[index]
                languageViewModel.setLanguage(selectedLang)
            }
        )

        SettingDropdownCard(
            icon = Icons.Default.Notifications,
            title = stringResource(R.string.notifications), // Добавь <string name="notifications">Уведомления</string>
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
