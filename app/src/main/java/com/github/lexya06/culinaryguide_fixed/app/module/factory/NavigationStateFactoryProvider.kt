package com.github.lexya06.culinaryguide_fixed.app.module.factory

import com.github.lexya06.culinaryguide_fixed.ui.component.module.navigation.state.NavigationState
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface NavigationStateFactoryProvider {
    fun provideNavigationStateFactory(): NavigationState.Factory
}