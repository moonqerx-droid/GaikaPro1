package com.gaika.pro.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alarms")
data class Alarm(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hour: Int,
    val minute: Int,
    val label: String = "",
    val isEnabled: Boolean = true,
    val repeatDays: String = "",  // "1,2,3,4,5" — дни недели (1=Пн)
    val mathDifficulty: Int = 1,  // 1=легко, 2=средне, 3=сложно
    val vibrate: Boolean = true
)
