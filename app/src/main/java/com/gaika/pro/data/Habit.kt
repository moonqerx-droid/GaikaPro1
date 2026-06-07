package com.gaika.pro.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Привычка / цель с напоминанием (вода, спорт и т.д.) */
@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val note: String = "",
    val hour: Int,
    val minute: Int,
    /** Сколько раз в день напоминать (1 = один раз в hour:minute) */
    val timesPerDay: Int = 1,
    /** Интервал между напоминаниями в часах, если timesPerDay > 1 */
    val intervalHours: Int = 4,
    val isEnabled: Boolean = true
)
