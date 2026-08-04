package com.adhd.todoreminder.reminder

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.adhd.todoreminder.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(NotificationHelper.EXTRA_TASK_ID, -1L)
        if (taskId == -1L) return

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.cancel(taskId.toInt())

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = AppDatabase.getInstance(context).taskDao()
                when (intent.action) {
                    NotificationHelper.ACTION_MARK_DONE -> {
                        dao.setDone(taskId, true)
                        AlarmScheduler(context).cancel(taskId)
                    }
                    NotificationHelper.ACTION_SNOOZE -> {
                        AlarmScheduler(context).scheduleSnooze(taskId, minutes = 10)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
