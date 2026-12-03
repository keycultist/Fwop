
package com.nyp.scaffoldingapp.alarms

import android.app.*
import android.content.*
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.nyp.scaffoldingapp.ui.pages.AlarmRingingActivity
import android.media.RingtoneManager

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        android.util.Log.d(
            "AlarmReceiver",
            "ALARM RECEIVER TRIGGERED!"

        )


        val alarmId = intent.getStringExtra("alarmId") ?: return

        val alarm = AlarmRepository.getAlarms(context)
            .find { it.id == alarmId } ?: return


        if (alarm.repeatDays.isNotEmpty()) {
            AlarmScheduler.schedule(context, alarm)
        }

        val channelId = "alarm_ringing_channel_v2"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                channelId,
                "Ringing Alarms",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Full-screen alarm notifications"

                val alarmSound = RingtoneManager.getDefaultUri(
                    RingtoneManager.TYPE_ALARM
                )

                setSound(
                    alarmSound,
                    android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                        .setContentType(
                            android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION
                        )
                        .build()
                )

                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 300, 500, 300, 500)

                lockscreenVisibility =
                    android.app.Notification.VISIBILITY_PUBLIC
            }

            val manager = context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

            manager.createNotificationChannel(channel)
        }

        val activityIntent = Intent(
            context,
            AlarmRingingActivity::class.java
        ).apply {
            putExtra("alarmId", alarm.id)
            putExtra("alarmName", alarm.name)
            putExtra("alarmDescription", alarm.description)

            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            alarm.id.hashCode(),
            activityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            context,
            channelId
        )
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(alarm.name)
            .setContentText(
                alarm.description.ifBlank { "Your alarm is ringing!" }
            )
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setContentIntent(fullScreenPendingIntent)
            .setOngoing(true)
            .setAutoCancel(false)
            .build()

        if (
            android.os.Build.VERSION.SDK_INT < 33 ||
            androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            NotificationManagerCompat.from(context).notify(
                alarm.id.hashCode(),
                notification
            )
        }
    }
}
