package com.gaika.pro.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getByDate(dateKey: String): JournalEntry?

    @Query("SELECT * FROM journal_entries WHERE dateKey >= :fromKey AND dateKey <= :toKey ORDER BY dateKey")
    suspend fun getBetween(fromKey: String, toKey: String): List<JournalEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: JournalEntry)
}
