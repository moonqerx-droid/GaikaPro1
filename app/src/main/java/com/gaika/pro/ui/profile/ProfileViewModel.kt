package com.gaika.pro.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.gaika.pro.data.AppDatabase
import com.gaika.pro.data.ProfileRepository
import com.gaika.pro.util.DayPickerHelper
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class ProfileViewModel(app: Application) : AndroidViewModel(app) {

    private val journalDao = AppDatabase.getInstance(app).journalDao()
    private val profileRepo = ProfileRepository(app)

    private val _userName = MutableLiveData(profileRepo.getUserName())
    val userName: LiveData<String> = _userName

    private val _weekStats = MutableLiveData(ProfileStats.from(emptyList()))
    val weekStats: LiveData<ProfileStats> = _weekStats

    private val _monthStats = MutableLiveData(ProfileStats.from(emptyList()))
    val monthStats: LiveData<ProfileStats> = _monthStats

    init {
        refreshStats()
    }

    fun setUserName(name: String) {
        profileRepo.setUserName(name)
        _userName.value = name.trim()
    }

    fun refreshStats() {
        viewModelScope.launch {
            val todayKey = DayPickerHelper.toDateKey(System.currentTimeMillis())
            val weekFrom = DayPickerHelper.toDateKey(daysAgo(6))
            val monthFrom = DayPickerHelper.toDateKey(daysAgo(29))
            _weekStats.value = ProfileStats.from(journalDao.getBetween(weekFrom, todayKey))
            _monthStats.value = ProfileStats.from(journalDao.getBetween(monthFrom, todayKey))
        }
    }

    private fun daysAgo(n: Int): Long {
        val cal = Calendar.getInstance(Locale.getDefault()).apply {
            add(Calendar.DAY_OF_YEAR, -n)
        }
        return cal.timeInMillis
    }
}
