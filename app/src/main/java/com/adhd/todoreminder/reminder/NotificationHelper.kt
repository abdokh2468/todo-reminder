package com.adhd.todoreminder.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.adhd.todoreminder.R
import com.adhd.todoreminder.data.Task

object NotificationHelper {

    const val CHANNEL_ID = "task_reminders"
    const val ACTION_MARK_DONE = "com.adhd.todoreminder.ACTION_MARK_DONE"
    const val ACTION_SNOOZE = "com.adhd.todoreminder.ACTION_SNOOZE"
    const val EXTRA_TASK_ID = "extra_task_id"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.channel_description)
                enableVibration(true)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    fun showReminder(context: Context, task: Task) {
        createChannel(context)

        val markDoneIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_MARK_DONE
            putExtra(EXTRA_TASK_ID, task.id)
        }
        val markDonePending = PendingIntent.getBroadcast(
            context, ("done" + task.id).hashCode(), markDoneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(EXTRA_TASK_ID, task.id)
        }
        val snoozePending = PendingIntent.getBroadcast(
            context, ("snooze" + task.id).hashCode(), snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val body = if (task.hasDeadline && task.deadlineAt != null) {
            context.getString(R.string.notif_body_with_deadline)
        } else {
            task.description
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_agenda)
            .setContentTitle(task.title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .addAction(0, context.getString(R.string.action_mark_done), markDonePending)
            .addAction(0, context.getString(R.string.action_snooze_10), snoozePending)
            .build()

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(task.id.toInt(), notification)
    }

    const val SUMMARY_NOTIFICATION_ID = 999999

    fun showDailySummary(context: Context, dueToday: List<Task>) {
        createChannel(context)

        val contentText = if (dueToday.isEmpty()) {
            "Nothing due today — clear day."
        } else {
            "${dueToday.size} task${if (dueToday.size == 1) "" else "s"} due today"
        }

        val style = NotificationCompat.InboxStyle()
        dueToday.take(6).forEach { style.addLine(it.title) }
        if (dueToday.size > 6) style.setSummaryText("+${dueToday.size - 6} more")

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_agenda)
            .setContentTitle("Today's tasks")
            .setContentText(contentText)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        if (dueToday.isNotEmpty()) builder.setStyle(style)

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(SUMMARY_NOTIFICATION_ID, builder.build())
    }
}
