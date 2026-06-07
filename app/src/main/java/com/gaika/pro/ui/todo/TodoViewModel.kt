package com.gaika.pro.ui.todo

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gaika.pro.AlarmScheduler
import com.gaika.pro.ProcrastinationHelper
import com.gaika.pro.data.AppDatabase
import com.gaika.pro.data.Task
import kotlinx.coroutines.launch

class TodoViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.getInstance(app).taskDao()
    val todos = dao.getTodoTasks()

    fun addTodo(title: String, reminderMillis: Long = 0L) = viewModelScope.launch {
        if (title.isBlank()) return@launch
        val task = Task(
            title = title.trim(),
            isTodo = true,
            hasAlarm = reminderMillis > 0,
            alarmMillis = reminderMillis
        )
        val id = dao.insert(task).toInt()
        val saved = task.copy(id = id)
        if (saved.hasAlarm) AlarmScheduler.scheduleTaskReminder(getApplication(), saved)
        ProcrastinationHelper.checkTodoStreak(getApplication())
    }

    fun toggleDone(task: Task) = viewModelScope.launch {
        val updated = task.copy(isDone = !task.isDone)
        dao.update(updated)
        if (updated.isDone) {
            AlarmScheduler.cancelTaskReminder(getApplication(), updated.id)
        } else if (updated.hasAlarm) {
            AlarmScheduler.scheduleTaskReminder(getApplication(), updated)
        }
        if (!updated.isDone) {
            ProcrastinationHelper.checkTodoStreak(getApplication())
        }
    }

    fun delete(task: Task) = viewModelScope.launch {
        AlarmScheduler.cancelTaskReminder(getApplication(), task.id)
        dao.delete(task)
    }
}
