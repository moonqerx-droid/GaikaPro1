package com.gaika.pro.ui.habits

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gaika.pro.AlarmScheduler
import com.gaika.pro.data.AppDatabase
import com.gaika.pro.data.Habit
import kotlinx.coroutines.launch

class HabitsViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.getInstance(app).habitDao()
    val habits = dao.getAll()

    fun addHabit(habit: Habit) = viewModelScope.launch {
        val id = dao.insert(habit).toInt()
        val saved = habit.copy(id = id)
        if (saved.isEnabled) AlarmScheduler.scheduleHabit(getApplication(), saved)
    }

    fun toggleHabit(habit: Habit) = viewModelScope.launch {
        val updated = habit.copy(isEnabled = !habit.isEnabled)
        dao.update(updated)
        if (updated.isEnabled) AlarmScheduler.scheduleHabit(getApplication(), updated)
        else AlarmScheduler.cancelHabit(getApplication(), updated.id)
    }

    fun deleteHabit(habit: Habit) = viewModelScope.launch {
        AlarmScheduler.cancelHabit(getApplication(), habit.id)
        dao.delete(habit)
    }
}
