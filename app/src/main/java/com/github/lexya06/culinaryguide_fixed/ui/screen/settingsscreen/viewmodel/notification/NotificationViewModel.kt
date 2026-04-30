package com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.viewmodel.notification

import androidx.lifecycle.viewModelScope
import com.github.lexya06.culinaryguide_fixed.app.notification.AlarmScheduler
import com.github.lexya06.culinaryguide_fixed.app.repository.notification.NotificationRepository
import com.github.lexya06.culinaryguide_fixed.ui.screen.settingsscreen.viewmodel.general.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val alarmScheduler: AlarmScheduler
) : BaseViewModel<Long>(notificationRepository, NotificationInterval.DEFAULT.timeInMillis) {

    fun setInterval(interval: NotificationInterval) {
        viewModelScope.launch {
            notificationRepository.setData(interval.timeInMillis)

            if (interval == NotificationInterval.OFF) {
                alarmScheduler.cancelAlarm()
            } else {
                alarmScheduler.scheduleRepeatingAlarm(interval.timeInMillis)
            }
        }
    }
}