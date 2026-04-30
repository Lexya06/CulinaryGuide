package com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.viewmodel.language

import androidx.lifecycle.viewModelScope
import com.github.lexya06.culinaryguide_fixed.app.repository.language.LanguageRepository
import com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.viewmodel.general.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class LanguageViewModel @Inject constructor(private val languageRepository: LanguageRepository) :
    BaseViewModel<String>(languageRepository, LanguageSigns.DEFAULT.toString()){

    fun setLanguage(signs: LanguageSigns){
        viewModelScope.launch {
            languageRepository.setData(signs.toString())
        }

    }


}