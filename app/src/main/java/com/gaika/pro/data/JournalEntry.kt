package com.gaika.pro.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey val dateKey: String,
    val note: String = "",
    /** 0 = не заполнено, 1–5 = оценка */
    val mood: Int = 0,
    val productivity: Int = 0,
    val selfSatisfaction: Int = 0,
    val energy: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)
