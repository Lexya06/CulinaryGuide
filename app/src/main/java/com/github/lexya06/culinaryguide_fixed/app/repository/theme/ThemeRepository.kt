package com.github.lexya06.culinaryguide_fixed.app.repository.theme

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.github.lexya06.culinaryguide_fixed.app.repository.BaseRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemeRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : BaseRepository<Boolean>(dataStore, THEME_KEY) {

    companion object{
        private val THEME_KEY = booleanPreferencesKey("dark_theme")
    }

}