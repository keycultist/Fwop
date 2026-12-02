
package com.nyp.scaffoldingapp.alarms

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.time.LocalDateTime
import java.time.ZoneId

object AlarmScheduler {

    fun schedule(context: Context, alarm: Alarm) {
        cancel(context, alarm.id)

        if (!alarm.enabled) return

        val group = AlarmRepository.getGroups(context)
            .find { it.id == alarm.groupId }

        if (alarm.groupId != null &&
            (group == null ||
                    !group.enabled ||
                    (group.pausedUntil != null &&
                            group.pausedUntil > System.currentTimeMillis()))
        ) return

        val nextTime = getNextTime(alarm) ?: return

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("alarmId", alarm.id)
            putExtra("alarmName", alarm.name)
            putExtra("alarmDescription", alarm.description)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarm.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val manager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            !manager.canScheduleExactAlarms()
        ) {
            return
        }

        manager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            nextTime,
            pendingIntent
        )
    }

    private fun getNextTime(alarm: Alarm): Long? {
        val now = LocalDateTime.now()

        if (alarm.repeatDays.isEmpty()) {
            var next = now.withHour(alarm.hour)
                .withMinute(alarm.minute)
                .withSecond(0)
                .withNano(0)

            if (!next.isAfter(now)) {
                next = next.plusDays(1)
            }

            return next.atZone(ZoneId.systemDefault())
                .toInstant().toEpochMilli()
        }

        for (i in 0..7) {
            val date = now.toLocalDate().plusDays(i.toLong())

            if (date.dayOfWeek.value !in alarm.repeatDays) continue

            val next = date.atTime(alarm.hour, alarm.minute)

            if (next.isAfter(now)) {
                return next.atZone(ZoneId.systemDefault())
                    .toInstant().toEpochMilli()
            }
        }

        return null
    }

    fun cancel(context: Context, alarmId: String) {
        val intent = Intent(context, AlarmReceiver::class.java)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val manager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        manager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun refreshAll(context: Context) {
        val alarms = AlarmRepository.getAlarms(context)

        alarms.forEach { alarm ->
            schedule(context, alarm)
        }
    }
}
