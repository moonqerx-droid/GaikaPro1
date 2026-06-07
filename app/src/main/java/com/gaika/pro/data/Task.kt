package com.gaika.pro.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val deadlineMillis: Long = 0L,  // timestamp дедлайна
    val isDone: Boolean = false,
    val hasAlarm: Boolean = false,
    val alarmMillis: Long = 0L,     // когда срабатывает напоминание
    val isTodo: Boolean = false,    // true = простой to-do без времени
    val isSchedule: Boolean = false,
    val scheduleKey: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
