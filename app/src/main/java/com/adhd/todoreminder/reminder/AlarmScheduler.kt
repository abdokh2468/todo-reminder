package com.adhd.todoreminder.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.adhd.todoreminder.data.Task

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    companion object {
        const val EXTRA_TASK_ID = "extra_task_id"
    }

    /** True if the app is allowed to schedule exact-time alarms (Android 12+ requires opt-in). */
    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else true
    }

    /** Schedule the first (or only) reminder notification for a task. */
    fun scheduleFirstReminder(task: Task) {
        val triggerAt = task.firstReminderAt ?: return
        scheduleAt(task.id, triggerAt)
    }

    /**
     * Called by the receiver after showing a repeating notification, to queue the next one.
     * intervalMinutes comes from the task's stored repeatIntervalMinutes.
     */
    fun scheduleNextRepeat(taskId: Long, intervalMinutes: Long) {
        val triggerAt = System.currentTimeMillis() + intervalMinutes * 60_000L
        scheduleAt(taskId, triggerAt)
    }

    /** Used by the "Snooze 10 min" notification action. */
    fun scheduleSnooze(taskId: Long, minutes: Long = 10) {
        val triggerAt = System.currentTimeMillis() + minutes * 60_000L
        scheduleAt(taskId, triggerAt)
    }

    private fun scheduleAt(taskId: Long, triggerAtMillis: Long) {
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            putExtra(EXTRA_TASK_ID, taskId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, taskId.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            // Falls back to an inexact alarm if the user hasn't granted exact-alarm permission.
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            return
        }

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }

    fun cancel(taskId: Long) {
        val intent = Intent(context, ReminderBroadcastReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, taskId.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    companion object {
        // Fixed, out-of-range request code so it never collides with a real task id.
        private const val SUMMARY_REQUEST_CODE = -100
    }

    private fun summaryPendingIntent(): PendingIntent {
        val intent = Intent(context, DailySummaryReceiver::class.java)
        return PendingIntent.getBroadcast(
            context, SUMMARY_REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /** Schedules (or reschedules) the daily summary for the next occurrence of hour:minute. */
    fun scheduleDailySummary(hour: Int, minute: Int) {
        val now = java.util.Calendar.getInstance()
        val trigger = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, hour)
            set(java.util.Calendar.MINUTE, minute)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        if (trigger.timeInMillis <= now.timeInMillis) {
            trigger.add(java.util.Calendar.DAY_OF_YEAR, 1)
        }

        val pendingIntent = summaryPendingIntent()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, trigger.timeInMillis, pendingIntent)
            return
        }
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP, trigger.timeInMillis, pendingIntent
        )
    }

    fun cancelDailySummary() {
        alarmManager.cancel(summaryPendingIntent())
    }
}
