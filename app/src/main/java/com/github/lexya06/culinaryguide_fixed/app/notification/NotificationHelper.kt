package com.github.lexya06.culinaryguide_fixed.app.notification

import android.app.NotificationChannel
import android.content.Context
import javax.inject.Inject
import javax.inject.Singleton
import android.app.NotificationManager
import androidx.core.app.NotificationCompat
import com.github.lexya06.culinaryguide_fixed.R
import dagger.hilt.android.qualifiers.ApplicationContext

@Singleton
class NotificationHelper @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val channelId = "schedule_channel"
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createChannel()
    }

    private fun createChannel() {

        val channel = NotificationChannel(
            channelId,
            "Exact notifications",
            NotificationManager.IMPORTANCE_HIGH
        )
        notificationManager.createNotificationChannel(channel)

    }

    fun showNotification(title: String, message: String) {
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
    }
}