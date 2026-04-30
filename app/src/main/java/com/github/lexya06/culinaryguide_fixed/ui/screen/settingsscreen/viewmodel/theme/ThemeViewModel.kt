package com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.viewmodel.theme

import androidx.lifecycle.viewModelScope
import com.github.lexya06.culinaryguide_fixed.app.repository.theme.ThemeRepository
import com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.viewmodel.general.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ThemeViewModel @Inject constructor(
    private val themeRepository: ThemeRepository
) : BaseViewModel<Boolean>(themeRepository, ThemeSigns.DEFAULT.toLogic()){


    fun toggleTheme(signs : ThemeSigns){
        viewModelScope.launch {
            themeRepository.setData(signs.toLogic())
        }
    }





}