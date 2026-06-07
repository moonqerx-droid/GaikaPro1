package com.gaika.pro.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.gaika.pro.data.AppDatabase
import com.gaika.pro.service.AlarmService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class ProcrastinationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val taskId = intent.getIntExtra(EXTRA_TASK_ID, -1)
        val customMessage = intent.getStringExtra(EXTRA_MESSAGE)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val shouldFire = when {
                    !customMessage.isNullOrBlank() -> true
                    taskId >= 0 -> {
                        val task = AppDatabase.getInstance(context).taskDao().getById(taskId)
                        task != null && !task.isDone && task.deadlineMillis <= System.currentTimeMillis()
                    }
                    else -> false
                }

                if (shouldFire) {
                    val message = customMessage ?: runBlocking {
                        AppDatabase.getInstance(context).taskDao().getById(taskId)?.title
                    }?.let { "Дедлайн прошёл: «$it». Выполни задачу!" }
                        ?: "Ты ничтожество, ничего не добьёшься в жизни, лошара"

                    val serviceIntent = Intent(context, AlarmService::class.java).apply {
                        putExtra(AlarmReceiver.EXTRA_TYPE, AlarmReceiver.TYPE_PROCRASTINATION)
                        putExtra(AlarmReceiver.EXTRA_LABEL, message)
                        putExtra(AlarmReceiver.EXTRA_ALARM_ID, taskId)
                    }
                    context.startForegroundService(serviceIntent)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val EXTRA_TASK_ID = "task_id"
        const val EXTRA_MESSAGE = "message"
    }
}
