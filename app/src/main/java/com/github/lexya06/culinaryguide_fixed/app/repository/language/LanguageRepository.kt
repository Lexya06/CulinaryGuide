package com.github.lexya06.culinaryguide_fixed.app.repository.language

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.github.lexya06.culinaryguide_fixed.app.repository.BaseRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LanguageRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
): BaseRepository<String>(dataStore, LANGUAGE_KEY) {
    companion object{
        private val LANGUAGE_KEY = stringPreferencesKey("language_mode")
    }
}