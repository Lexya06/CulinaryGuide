package com.github.lexya06.culinaryguide_fixed

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.CulinaryGuideNavigation
import com.github.lexya06.culinaryguide_fixed.ui.settings.manager.LanguageManager
import com.github.lexya06.culinaryguide_fixed.ui.settings.manager.RestartManager
import com.github.lexya06.culinaryguide_fixed.ui.settings.manager.ThemeManager
import com.github.lexya06.culinaryguide_fixed.ui.settings.provider.AppProviders
import dagger.hilt.android.AndroidEntryPoint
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