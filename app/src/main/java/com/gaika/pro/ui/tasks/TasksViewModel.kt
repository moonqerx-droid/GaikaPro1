package com.gaika.pro.ui.tasks

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.gaika.pro.AlarmScheduler
import com.gaika.pro.ProcrastinationHelper
import com.gaika.pro.data.AppDatabase
import com.gaika.pro.data.Task
import com.gaika.pro.util.DayPickerHelper
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class TasksViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.getInstance(app).taskDao()
    private val allTasks = dao.getTimedTasks()

    private val weekStartMillis = MutableLiveData(
        DayPickerHelper.startOfWeekMonday(System.currentTimeMillis())
    )
    private val selectedDayMillis = MutableLiveData(
        DayPickerHelper.startOfDay(System.currentTimeMillis())
    )

    val dateChips: LiveData<List<DateChipItem>> = MediatorLiveData<List<DateChipItem>>().apply {
        fun rebuild() {
            value = DayPickerHelper.buildWeekChips(
                weekStartMillis.value ?: 0L,
                selectedDayMillis.value ?: 0L
            )
        }
        addSource(weekStartMillis) { rebuild() }
        addSource(selectedDayMillis) { rebuild() }
    }

    val tasksForSelectedDay: LiveData<List<Task>> = MediatorLiveData<List<Task>>().apply {
        fun filter() {
            val day = selectedDayMillis.value ?: return
            val list = allTasks.value.orEmpty().filter { task ->
                task.deadlineMillis > 0 && DayPickerHelper.isSameDay(task.deadlineMillis, day)
            }
            value = list
        }
        addSource(allTasks) { filter() }
        addSource(selectedDayMillis) { filter() }
    }

    fun selectDay(dayStartMillis: Long) {
        selectedDayMillis.value = dayStartMillis
    }

    fun selectedDayStart(): Long =
        selectedDayMillis.value ?: DayPickerHelper.startOfDay(System.currentTimeMillis())

    fun showPreviousWeek() {
        val cal = Calendar.getInstance(Locale.getDefault()).apply {
            timeInMillis = weekStartMillis.value ?: System.currentTimeMillis()
            add(Calendar.DAY_OF_YEAR, -7)
        }
        weekStartMillis.value = cal.timeInMillis
        selectedDayMillis.value = cal.timeInMillis
    }

    fun showNextWeek() {
        val cal = Calendar.getInstance(Locale.getDefault()).apply {
            timeInMillis = weekStartMillis.value ?: System.currentTimeMillis()
            add(Calendar.DAY_OF_YEAR, 7)
        }
        weekStartMillis.value = cal.timeInMillis
        selectedDayMillis.value = cal.timeInMillis
    }

    fun goToToday() {
        val today = DayPickerHelper.startOfDay(System.currentTimeMillis())
        weekStartMillis.value = DayPickerHelper.startOfWeekMonday(today)
        selectedDayMillis.value = today
    }

    fun addTask(task: Task) = viewModelScope.launch {
        val id = dao.insert(task).toInt()
        val saved = task.copy(id = id)
        if (saved.hasAlarm) AlarmScheduler.scheduleTaskReminder(getApplication(), saved)
        if (!saved.isSchedule && saved.deadlineMillis > 0) {
            ProcrastinationHelper.scheduleTaskDeadlineCheck(
                getApplication(), saved.id, saved.deadlineMillis
            )
        }
        if (saved.deadlineMillis > 0) {
            selectedDayMillis.postValue(DayPickerHelper.startOfDay(saved.deadlineMillis))
            weekStartMillis.postValue(DayPickerHelper.startOfWeekMonday(saved.deadlineMillis))
        }
    }

    fun toggleDone(task: Task) = viewModelScope.launch {
        val updated = task.copy(isDone = !task.isDone)
        dao.update(updated)
        if (updated.isDone) {
            AlarmScheduler.cancelTaskReminder(getApplication(), updated.id)
            if (!updated.isSchedule) {
                ProcrastinationHelper.cancelTaskDeadlineCheck(getApplication(), updated.id)
            }
        } else if (!updated.isSchedule && updated.deadlineMillis > 0) {
            ProcrastinationHelper.scheduleTaskDeadlineCheck(
                getApplication(), updated.id, updated.deadlineMillis
            )
        }
    }

    fun deleteTask(task: Task) = viewModelScope.launch {
        AlarmScheduler.cancelTaskReminder(getApplication(), task.id)
        if (!task.isSchedule) {
            ProcrastinationHelper.cancelTaskDeadlineCheck(getApplication(), task.id)
        }
        dao.delete(task)
    }
}
