package com.gaika.pro.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE isTodo = 0 ORDER BY deadlineMillis ASC")
    fun getTimedTasks(): LiveData<List<Task>>

    @Query("SELECT * FROM tasks WHERE isTodo = 1 ORDER BY createdAt DESC")
    fun getTodoTasks(): LiveData<List<Task>>

    @Query("SELECT * FROM tasks WHERE isTodo = 0 AND isDone = 0 AND deadlineMillis > 0 AND deadlineMillis < :now")
    suspend fun getOverdueTasks(now: Long): List<Task>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getById(id: Int): Task?

    @Query("SELECT COUNT(*) FROM tasks WHERE isTodo = 1 AND isDone = 0")
    suspend fun getIncompleteTodoCount(): Int

    @Query("SELECT * FROM tasks WHERE hasAlarm = 1 AND isDone = 0 AND alarmMillis > 0")
    suspend fun getEnabledReminders(): List<Task>

    @Query("SELECT * FROM tasks WHERE isTodo = 1 AND isDone = 0 ORDER BY createdAt ASC")
    suspend fun getIncompleteTodos(): List<Task>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: Task): Long

    @Update
    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)

    @Query("DELETE FROM tasks WHERE isSchedule = 1")
    suspend fun deleteAllSchedule()
}
