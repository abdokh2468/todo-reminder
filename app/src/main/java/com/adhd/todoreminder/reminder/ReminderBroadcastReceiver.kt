package com.adhd.todoreminder.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.adhd.todoreminder.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(AlarmScheduler.EXTRA_TASK_ID, -1L)
        if (taskId == -1L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = AppDatabase.getInstance(context).taskDao()
                val task = dao.getTaskById(taskId)

                if (task != null && !task.isDone) {
                    NotificationHelper.showReminder(context, task)

                    if (task.isRepeating && task.repeatIntervalMinutes != null) {
                        AlarmScheduler(context).scheduleNextRepeat(
                            task.id, task.repeatIntervalMinutes
                        )
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
