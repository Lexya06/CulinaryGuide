package com.github.lexya06.culinaryguide_fixed

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.CulinaryGuideNavigation
import com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.MainContent
import com.github.lexya06.culinaryguide_fixed.ui.settings.manager.LanguageManager
import com.github.lexya06.culinaryguide_fixed.ui.settings.manager.RestartManager
import com.github.lexya06.culinaryguide_fixed.ui.settings.manager.ThemeManager
import com.github.lexya06.culinaryguide_fixed.ui.settings.provider.AppProviders
import com.github.lexya06.culinaryguide_fixed.ui.settings.viewmodel.language.LanguageSigns
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var restartManager: RestartManager
    @Inject
    lateinit var languageManager: LanguageManager

    @Inject
    lateinit var themeManager: ThemeManager
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        actionBar?.hide()
        setContent {

            AppProviders(
                themeManager,
                languageManager
            ) {
              CulinaryGuideNavigation()



            }


        }


    }

}