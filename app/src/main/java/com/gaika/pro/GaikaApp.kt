package com.gaika.pro

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.gaika.pro.schedule.UniversityScheduleImporter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class GaikaApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        appScope.launch {
            UniversityScheduleImporter(this@GaikaApp).importIfNeeded()
        }
    }

    private fun createNotificationChannels() {
        val manager = getSystemService(NotificationManager::class.java)

        val alarmChannel = NotificationChannel(
            CHANNEL_ALARM, "Будильники", NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Уведомления будильника"
            setBypassDnd(true)
        }

        val taskChannel = NotificationChannel(
            CHANNEL_TASK, "Задачи", NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Напоминания о задачах"
        }

        val procrastChannel = NotificationChannel(
            CHANNEL_PROCRASTINATION, "Борьба с прокрастинацией", NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Ты не выполнил задачи!"
            setBypassDnd(true)
        }

        val habitChannel = NotificationChannel(
            CHANNEL_HABIT, "Цели и привычки", NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Напоминания о целях"
        }

        manager.createNotificationChannels(
            listOf(alarmChannel, taskChannel, procrastChannel, habitChannel)
        )
    }

    companion object {
        const val CHANNEL_ALARM = "channel_alarm"
        const val CHANNEL_TASK = "channel_task"
        const val CHANNEL_PROCRASTINATION = "channel_procrastination"
        const val CHANNEL_HABIT = "channel_habit"
    }
}
