package com.github.lexya06.culinaryguide_fixed.app.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlarmScheduler @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    // Единый PendingIntent для установки и отмены
    private fun getPendingIntent(): PendingIntent {
        val intent = Intent(context, NotificationReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun scheduleRepeatingAlarm(intervalMillis: Long) {
        val pendingIntent = getPendingIntent()
        val triggerTime = System.currentTimeMillis() + intervalMillis

        // setInexactRepeating - экономный повторяющийся таймер.
        // Не требует разрешения SCHEDULE_EXACT_ALARM!
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP, // Пробуждает устройство, если экран выключен
            triggerTime,             // Когда сработает первый раз
            intervalMillis,          // С каким интервалом повторять дальше
            pendingIntent
        )
    }

    fun cancelAlarm() {
        // Отменяем задачу
        alarmManager.cancel(getPendingIntent())
    }
}