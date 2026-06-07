package com.gaika.pro.util

import com.gaika.pro.ui.tasks.DateChipItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object DayPickerHelper {

    private val dayNameFormat = SimpleDateFormat("EE", Locale("ru"))
    private val dayNumberFormat = SimpleDateFormat("d", Locale.getDefault())
    val dateKeyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun startOfDay(millis: Long): Long {
        val cal = Calendar.getInstance(Locale.getDefault()).apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun startOfWeekMonday(millis: Long): Long {
        val cal = Calendar.getInstance(Locale.getDefault()).apply {
            timeInMillis = startOfDay(millis)
            val dow = get(Calendar.DAY_OF_WEEK)
            val daysFromMonday = when (dow) {
                Calendar.SUNDAY -> 6
                else -> dow - Calendar.MONDAY
            }
            add(Calendar.DAY_OF_YEAR, -daysFromMonday)
        }
        return cal.timeInMillis
    }

    fun isSameDay(a: Long, b: Long): Boolean = startOfDay(a) == startOfDay(b)

    fun toDateKey(millis: Long): String = dateKeyFormat.format(millis)

    fun fromDateKey(key: String): Long = dateKeyFormat.parse(key)?.time ?: System.currentTimeMillis()

    fun buildWeekChips(weekStart: Long, selectedDay: Long): List<DateChipItem> {
        val today = startOfDay(System.currentTimeMillis())
        val selected = startOfDay(selectedDay)
        return (0 until 7).map { offset ->
            val cal = Calendar.getInstance(Locale.getDefault()).apply {
                timeInMillis = weekStart
                add(Calendar.DAY_OF_YEAR, offset)
            }
            val dayStart = cal.timeInMillis
            DateChipItem(
                dayStartMillis = dayStart,
                dayName = dayNameFormat.format(cal.time).replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
                },
                dayNumber = dayNumberFormat.format(cal.time),
                isToday = dayStart == today,
                isSelected = dayStart == selected
            )
        }
    }
}
