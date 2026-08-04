package com.adhd.todoreminder.data

import androidx.lifecycle.LiveData
import com.adhd.todoreminder.reminder.AlarmScheduler

class TaskRepository(
    private val dao: TaskDao,
    private val alarmScheduler: AlarmScheduler
) {

    val allTasks: LiveData<List<Task>> = dao.getAllTasks()

    suspend fun getTaskById(id: Long): Task? = dao.getTaskById(id)

    /** Insert or update a task, then (re)schedule or cancel its alarm accordingly. */
    suspend fun save(task: Task) {
        val id = if (task.id == 0L) dao.insert(task) else {
            dao.update(task)
            task.id
        }
        val saved = task.copy(id = id)
        alarmScheduler.cancel(saved.id)
        if (saved.reminderEnabled && !saved.isDone && saved.firstReminderAt != null) {
            alarmScheduler.scheduleFirstReminder(saved)
        }
    }

    suspend fun delete(task: Task) {
        alarmScheduler.cancel(task.id)
        dao.delete(task)
    }

    suspend fun setDone(task: Task, done: Boolean) {
        dao.setDone(task.id, done)
        if (done) {
            // Stop nagging once the task is complete.
            alarmScheduler.cancel(task.id)
        } else if (task.reminderEnabled && task.firstReminderAt != null) {
            alarmScheduler.scheduleFirstReminder(task)
        }
    }

    /** Re-arm every active reminder — used after a device reboot. */
    suspend fun rescheduleAllActiveReminders() {
        dao.getAllActiveReminders().forEach { task ->
            task.firstReminderAt?.let {
                alarmScheduler.scheduleFirstReminder(task)
            }
        }
    }
}
