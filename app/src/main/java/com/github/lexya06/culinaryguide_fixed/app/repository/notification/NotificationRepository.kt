package com.github.lexya06.culinaryguide_fixed.app.repository.notification

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.stringPreferencesKey
import com.github.lexya06.culinaryguide_fixed.app.repository.BaseRepository
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepository @Inject constructor(
    dataStore: DataStore<Preferences>
) : BaseRepository<Long>(dataStore, NOTIFICATION_INTERVAL_KEY) {

    companion object {
        private val NOTIFICATION_INTERVAL_KEY = longPreferencesKey("notification_interval")
    }
}