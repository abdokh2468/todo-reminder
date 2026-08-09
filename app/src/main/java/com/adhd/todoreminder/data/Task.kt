package com.adhd.todoreminder.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A single to-do item.
 *
 * Reminder model:
 * - hasDeadline: whether this task has a due date/time at all.
 * - deadlineAt: epoch millis of the deadline (null if no deadline).
 * - reminderEnabled: whether to notify about this task at all.
 * - firstReminderAt: epoch millis of the first/only notification.
 * - isRepeating: if true, keep re-notifying every repeatIntervalMinutes until isDone.
 * - repeatIntervalMinutes: gap between repeat notifications (null if not repeating).
 */
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val isDone: Boolean = false,

    val hasDeadline: Boolean = false,
    val deadlineAt: Long? = null,

    val reminderEnabled: Boolean = false,
    val firstReminderAt: Long? = null,

    val isRepeating: Boolean = false,
    val repeatIntervalMinutes: Long? = null,

    val category: String = "",
    /** 0 = low, 1 = medium, 2 = high */
    val priority: Int = 1,

    val createdAt: Long = System.currentTimeMillis()
)

object Priority {
    const val LOW = 0
    const val MEDIUM = 1
    const val HIGH = 2

    fun label(value: Int): String = when (value) {
        LOW -> "Low"
        HIGH -> "High"
        else -> "Medium"
    }
}
