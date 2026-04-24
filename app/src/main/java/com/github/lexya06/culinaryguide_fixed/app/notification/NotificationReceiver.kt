package com.github.lexya06.culinaryguide_fixed.app.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class NotificationReceiver : BroadcastReceiver() {

    @Inject
    lateinit var notificationHelper: NotificationHelper

    override fun onReceive(context: Context, intent: Intent) {
        notificationHelper.showNotification(
            title = "Напоминание",
            message = "Может, пришло время поготовить? Мы всегда вам рады."
        )
    }
}