package com.github.lexya06.culinaryguide_fixed.app.module

import com.github.lexya06.culinaryguide_fixed.ui.theme.ThemeColors
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class ThemeColorsModule {
    @Singleton
    @Provides
    fun provideThemeColors(): ThemeColors{
        return ThemeColors()
    }
}