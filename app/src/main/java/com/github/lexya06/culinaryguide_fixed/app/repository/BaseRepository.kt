package com.github.lexya06.culinaryguide_fixed.app.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
abstract class BaseRepository<T> (
    private val dataStore: DataStore<Preferences>,
    private val repositoryKey: Preferences.Key<T>
) {
    fun getData(): Flow<T?> {
        return dataStore.data.map {
            preferences ->
                preferences[repositoryKey]
        }
    }
    suspend fun setData(data: T){
        dataStore.edit {
            preferences ->
                preferences[repositoryKey] = data
        }
    }

    suspend fun clearData() {
        dataStore.edit { preferences ->
            preferences.remove(repositoryKey)
        }
    }

}