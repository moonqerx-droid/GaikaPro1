package com.gaika.pro

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.gaika.pro.data.AppDatabase
import com.gaika.pro.receiver.ProcrastinationReceiver
import kotlinx.coroutines.runBlocking

object ProcrastinationHelper {

    const val TODO_STREAK_THRESHOLD = 3

    /** Срабатывает, если в To-Do накопилось несколько невыполненных задач подряд */
    fun checkTodoStreak(context: Context) {
        val count = runBlocking {
            AppDatabase.getInstance(context).taskDao().getIncompleteTodoCount()
        }
        if (count >= TODO_STREAK_THRESHOLD) {
            triggerProcrastination(
                context,
                "У тебя $count невыполненных задач! Хватит откладывать — займись делами!"
            )
        }
    }

    fun triggerProcrastination(context: Context, message: String) {
        val serviceIntent = Intent(context, com.gaika.pro.service.AlarmService::class.java).apply {
            putExtra(com.gaika.pro.receiver.AlarmReceiver.EXTRA_TYPE, com.gaika.pro.receiver.AlarmReceiver.TYPE_PROCRASTINATION)
            putExtra(com.gaika.pro.receiver.AlarmReceiver.EXTRA_LABEL, message)
            putExtra(com.gaika.pro.receiver.AlarmReceiver.EXTRA_ALARM_ID, -1)
        }
        context.startForegroundService(serviceIntent)
    }

    fun scheduleTaskDeadlineCheck(context: Context, taskId: Int, deadlineMillis: Long) {
        if (deadlineMillis <= System.currentTimeMillis()) return
        val manager = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, ProcrastinationReceiver::class.java).apply {
            putExtra(ProcrastinationReceiver.EXTRA_TASK_ID, taskId)
        }
        val pending = PendingIntent.getBroadcast(
            context, taskId + 200_000, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        manager.setAlarmClock(AlarmManager.AlarmClockInfo(deadlineMillis, pending), pending)
    }

    fun cancelTaskDeadlineCheck(context: Context, taskId: Int) {
        val manager = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, ProcrastinationReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context, taskId + 200_000, intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        pending?.let { manager.cancel(it) }
    }
}
