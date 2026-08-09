package com.adhd.todoreminder.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.adhd.todoreminder.data.AppDatabase
import com.adhd.todoreminder.data.Prefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

class DailySummaryReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (!Prefs.isSummaryEnabled(context)) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = AppDatabase.getInstance(context).taskDao()
                val startOfDay = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                val endOfDay = startOfDay + 24 * 60 * 60 * 1000L - 1

                val dueToday = dao.getTasksDueBetween(startOfDay, endOfDay)
                NotificationHelper.showDailySummary(context, dueToday)

                // Queue tomorrow's summary at the same time.
                AlarmScheduler(context).scheduleDailySummary(
                    Prefs.getSummaryHour(context), Prefs.getSummaryMinute(context)
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
