package com.gaika.pro.ui.journal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.gaika.pro.data.AppDatabase
import com.gaika.pro.data.JournalEntry
import com.gaika.pro.ui.tasks.DateChipItem
import com.gaika.pro.util.DayPickerHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class JournalViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.getInstance(app).journalDao()

    private val weekStartMillis = MutableLiveData(DayPickerHelper.startOfWeekMonday(System.currentTimeMillis()))
    private val selectedDayMillis = MutableLiveData(DayPickerHelper.startOfDay(System.currentTimeMillis()))
    private val currentEntry = MutableLiveData<JournalEntry?>()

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

    val entry: LiveData<JournalEntry?> = currentEntry

    private var saveJob: Job? = null

    init {
        loadEntryForSelectedDay()
    }

    fun selectDay(dayStartMillis: Long) {
        selectedDayMillis.value = dayStartMillis
        loadEntryForSelectedDay()
    }

    fun showPreviousWeek() {
        shiftWeek(-7)
    }

    fun showNextWeek() {
        shiftWeek(7)
    }

    fun goToToday() {
        val today = DayPickerHelper.startOfDay(System.currentTimeMillis())
        weekStartMillis.value = DayPickerHelper.startOfWeekMonday(today)
        selectedDayMillis.value = today
        loadEntryForSelectedDay()
    }

    fun selectedDayStart(): Long =
        selectedDayMillis.value ?: DayPickerHelper.startOfDay(System.currentTimeMillis())

    fun save(
        note: String,
        mood: Int,
        productivity: Int,
        selfSatisfaction: Int,
        energy: Int
    ) {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(400)
            val key = DayPickerHelper.toDateKey(selectedDayStart())
            val entry = JournalEntry(
                dateKey = key,
                note = note.trim(),
                mood = mood,
                productivity = productivity,
                selfSatisfaction = selfSatisfaction,
                energy = energy,
                updatedAt = System.currentTimeMillis()
            )
            dao.upsert(entry)
            currentEntry.postValue(entry)
        }
    }

    private fun shiftWeek(days: Int) {
        val cal = Calendar.getInstance(Locale.getDefault()).apply {
            timeInMillis = weekStartMillis.value ?: System.currentTimeMillis()
            add(Calendar.DAY_OF_YEAR, days)
        }
        weekStartMillis.value = cal.timeInMillis
        selectedDayMillis.value = cal.timeInMillis
        loadEntryForSelectedDay()
    }

    private fun loadEntryForSelectedDay() {
        viewModelScope.launch {
            val key = DayPickerHelper.toDateKey(selectedDayStart())
            currentEntry.value = dao.getByDate(key) ?: JournalEntry(dateKey = key)
        }
    }
}
