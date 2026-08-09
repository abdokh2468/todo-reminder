package com.adhd.todoreminder.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks ORDER BY isDone ASC, priority DESC, hasDeadline DESC, deadlineAt ASC, createdAt DESC")
    fun getAllTasks(): LiveData<List<Task>>

    @Query("SELECT * FROM tasks WHERE isDone = 0 AND hasDeadline = 1 AND deadlineAt BETWEEN :startOfDay AND :endOfDay ORDER BY priority DESC, deadlineAt ASC")
    suspend fun getTasksDueBetween(startOfDay: Long, endOfDay: Long): List<Task>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskById(id: Long): Task?

    @Insert
    suspend fun insert(task: Task): Long

    @Update
    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)

    @Query("UPDATE tasks SET isDone = :done WHERE id = :id")
    suspend fun setDone(id: Long, done: Boolean)

    @Query("SELECT * FROM tasks WHERE reminderEnabled = 1 AND isDone = 0")
    suspend fun getAllActiveReminders(): List<Task>
}
