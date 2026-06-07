package com.gaika.pro.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.gaika.pro.AlarmScheduler
import com.gaika.pro.data.AppDatabase
import com.gaika.pro.service.AlarmService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            AlarmScheduler.rescheduleAllAfterBoot(context)
            return
        }

        val alarmId = intent.getIntExtra(EXTRA_ALARM_ID, -1)
        val label = intent.getStringExtra(EXTRA_LABEL) ?: ""
        val type = intent.getIntExtra(EXTRA_TYPE, TYPE_ALARM)

        val serviceIntent = Intent(context, AlarmService::class.java).apply {
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_LABEL, label)
            putExtra(EXTRA_TYPE, type)
        }
        context.startForegroundService(serviceIntent)

        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getInstance(context)
            when (type) {
                TYPE_ALARM -> if (alarmId > 0) {
                    db.alarmDao().getById(alarmId)?.takeIf { it.isEnabled }
                        ?.let { AlarmScheduler.scheduleAlarm(context, it) }
                }
                TYPE_HABIT -> {
                    val habitId = intent.getIntExtra(EXTRA_HABIT_ID, -1)
                    db.habitDao().getById(habitId)?.takeIf { it.isEnabled }
                        ?.let { AlarmScheduler.scheduleHabit(context, it) }
                }
            }
        }
    }

    companion object {
        const val EXTRA_ALARM_ID = "alarm_id"
        const val EXTRA_LABEL = "label"
        const val EXTRA_TYPE = "type"
        const val EXTRA_HABIT_ID = "habit_id"
        const val TYPE_ALARM = 0
        const val TYPE_TASK = 1
        const val TYPE_PROCRASTINATION = 2
        const val TYPE_HABIT = 3
    }
}
