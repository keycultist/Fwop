package com.nyp.scaffoldingapp.reminders

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.nyp.scaffoldingapp.ui.data.Task
import com.nyp.scaffoldingapp.ui.data.formatDuration
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object ReminderScheduler {
    const val CHANNEL_ID = "task_reminders"
    const val EXTRA_TITLE = "title"
    const val EXTRA_BODY = "body"

    /** Cancels any existing alarm, then sets a new one if the task needs it. */
    fun schedule(context: Context, task: Task) {
        cancel(context, task.id)
        val at = task.reminderAt ?: return
        if (task.isDone) return

        val triggerMs = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        if (triggerMs <= System.currentTimeMillis()) return

        val time = task.startTime.format(DateTimeFormatter.ofPattern("h:mm a"))
        val body = "Starts at $time · ${formatDuration(task.durationMinutes)}"

        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerMs,
            pendingIntent(context, task.id, task.title, body)
        )
    }

    fun cancel(context: Context, taskId: String) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pendingIntent(context, taskId))
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = context.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Task reminders", NotificationManager.IMPORTANCE_HIGH)
            )
        }
    }

    private fun pendingIntent(
        context: Context, taskId: String, title: String = "", body: String = ""
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
        }
        return PendingIntent.getBroadcast(
            context, taskId.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}