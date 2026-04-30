package com.github.lexya06.culinaryguide_fixed

import android.app.Application
import com.github.lexya06.culinaryguide_fixed.model.network.connectivity.RealtimeObserver
import com.github.lexya06.culinaryguide_fixed.model.network.connectivity.SyncManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class CulinaryGuideApp : Application(){
    // Hilt автоматически создаст инстанс при старте приложения,
    // что триггернет блок init и подключение к веб-сокету.
    @Inject
    lateinit var realtimeObserver: RealtimeObserver


}