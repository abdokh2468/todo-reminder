package com.adhd.todoreminder.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.adhd.todoreminder.data.AppDatabase
import com.adhd.todoreminder.data.Prefs
import com.adhd.todoreminder.data.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = AppDatabase.getInstance(context).taskDao()
                val scheduler = AlarmScheduler(context)
                val repository = TaskRepository(dao, scheduler)
                repository.rescheduleAllActiveReminders()

                if (Prefs.isSummaryEnabled(context)) {
                    scheduler.scheduleDailySummary(
                        Prefs.getSummaryHour(context), Prefs.getSummaryMinute(context)
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
