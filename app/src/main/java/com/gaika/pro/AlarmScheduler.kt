package com.gaika.pro

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.gaika.pro.data.Alarm
import com.gaika.pro.data.AppDatabase
import com.gaika.pro.data.Habit
import com.gaika.pro.data.Task
import com.gaika.pro.receiver.AlarmReceiver
import kotlinx.coroutines.runBlocking
import java.util.Calendar

object AlarmScheduler {

    private const val HABIT_ID_OFFSET = 300_000

    fun scheduleAlarm(context: Context, alarm: Alarm) {
        if (!alarm.isEnabled) return
        val manager = context.getSystemService(AlarmManager::class.java)
        val intent = alarmIntent(context, alarm.id, alarm.label, AlarmReceiver.TYPE_ALARM)
        val pending = pendingBroadcast(context, alarm.id, intent)
        val triggerAt = nextTriggerMillis(alarm.hour, alarm.minute)
        manager.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAt, pending), pending)
    }

    fun cancelAlarm(context: Context, alarm: Alarm) {
        cancelPending(context, alarm.id)
    }

    fun scheduleTaskReminder(context: Context, task: Task) {
        if (!task.hasAlarm || task.alarmMillis <= 0) return
        val manager = context.getSystemService(AlarmManager::class.java)
        val intent = alarmIntent(
            context, task.id + 100_000, task.title, AlarmReceiver.TYPE_TASK
        )
        val pending = pendingBroadcast(context, task.id + 100_000, intent)
        val triggerAt = if (task.alarmMillis > System.currentTimeMillis()) {
            task.alarmMillis
        } else {
            return
        }
        manager.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAt, pending), pending)
    }

    fun cancelTaskReminder(context: Context, taskId: Int) {
        cancelPending(context, taskId + 100_000)
    }

    fun scheduleHabit(context: Context, habit: Habit) {
        if (!habit.isEnabled) return
        cancelHabit(context, habit.id)
        val times = habit.timesPerDay.coerceIn(1, 6)
        val interval = habit.intervalHours.coerceAtLeast(1)
        repeat(times) { index ->
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, habit.hour)
                set(Calendar.MINUTE, habit.minute)
                set(Calendar.SECOND, 0)
                add(Calendar.HOUR_OF_DAY, interval * index)
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            val requestCode = habit.id + HABIT_ID_OFFSET + index
            val label = if (times > 1) {
                "${habit.title} (${index + 1}/$times)"
            } else {
                habit.title
            }
            val manager = context.getSystemService(AlarmManager::class.java)
            val intent = alarmIntent(context, requestCode, label, AlarmReceiver.TYPE_HABIT).apply {
                putExtra(AlarmReceiver.EXTRA_HABIT_ID, habit.id)
            }
            val pending = pendingBroadcast(context, requestCode, intent)
            manager.setAlarmClock(
                AlarmManager.AlarmClockInfo(cal.timeInMillis, pending), pending
            )
        }
    }

    fun cancelHabit(context: Context, habitId: Int) {
        for (index in 0 until 6) {
            cancelPending(context, habitId + HABIT_ID_OFFSET + index)
        }
    }

    fun rescheduleAllAfterBoot(context: Context) {
        runBlocking {
            val db = AppDatabase.getInstance(context)
            db.alarmDao().getEnabled().forEach { scheduleAlarm(context, it) }
            db.taskDao().getEnabledReminders().forEach { scheduleTaskReminder(context, it) }
            db.habitDao().getEnabled().forEach { scheduleHabit(context, it) }
        }
    }

    private fun alarmIntent(
        context: Context,
        requestId: Int,
        label: String,
        type: Int
    ): Intent = Intent(context, AlarmReceiver::class.java).apply {
        putExtra(AlarmReceiver.EXTRA_ALARM_ID, requestId)
        putExtra(AlarmReceiver.EXTRA_LABEL, label)
        putExtra(AlarmReceiver.EXTRA_TYPE, type)
    }

    private fun pendingBroadcast(context: Context, requestCode: Int, intent: Intent): PendingIntent =
        PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    private fun cancelPending(context: Context, requestCode: Int) {
        val manager = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, AlarmReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        pending?.let { manager.cancel(it) }
    }

    private fun nextTriggerMillis(hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }
}
