package com.gaika.pro.ui.alarm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gaika.pro.AlarmScheduler
import com.gaika.pro.data.AppDatabase
import com.gaika.pro.data.Alarm
import kotlinx.coroutines.launch

class AlarmViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.getInstance(app).alarmDao()
    val alarms = dao.getAll()

    fun addAlarm(alarm: Alarm) = viewModelScope.launch {
        val id = dao.insert(alarm).toInt()
        val saved = alarm.copy(id = id)
        if (saved.isEnabled) AlarmScheduler.scheduleAlarm(getApplication(), saved)
    }

    fun toggleAlarm(alarm: Alarm) = viewModelScope.launch {
        val updated = alarm.copy(isEnabled = !alarm.isEnabled)
        dao.update(updated)
        if (updated.isEnabled) AlarmScheduler.scheduleAlarm(getApplication(), updated)
        else AlarmScheduler.cancelAlarm(getApplication(), updated)
    }

    fun deleteAlarm(alarm: Alarm) = viewModelScope.launch {
        AlarmScheduler.cancelAlarm(getApplication(), alarm)
        dao.delete(alarm)
    }
}
