
package com.nyp.scaffoldingapp.alarms

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import java.time.LocalDateTime
import java.time.ZoneId

object AlarmScheduler {

    private const val TAG = "AlarmScheduler"

    private fun pendingIntent(
        context: Context,
        alarmId: String
    ): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("alarmId", alarmId)
        }

        return PendingIntent.getBroadcast(
            context,
            alarmId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun getManager(context: Context) =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun hasExactAlarmPermission(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                getManager(context).canScheduleExactAlarms()
    }

    fun schedule(context: Context, alarm: Alarm) {
        Log.d(TAG, "Trying to schedule: ${alarm.name}, ID: ${alarm.id}")

        cancel(context, alarm.id)

        if (!alarm.enabled) {
            Log.d(TAG, "Alarm is disabled. Not scheduling.")
            return
        }

        if (!hasExactAlarmPermission(context)) {
            Log.e(TAG, "Exact alarm permission NOT granted!")
            return
        }

        val group = alarm.groupId?.let { id ->
            AlarmRepository.getGroups(context).find { it.id == id }
        }

        if (alarm.groupId != null && group == null) {
            Log.e(TAG, "Alarm group not found.")
            return
        }

        if (group != null && !group.enabled) {
            Log.d(TAG, "Alarm group is disabled.")
            return
        }

        val now = LocalDateTime.now()
        val pausedUntil = group?.pausedUntil

        val referenceTime = if (
            pausedUntil != null &&
            pausedUntil > System.currentTimeMillis()
        ) {
            LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(pausedUntil),
                ZoneId.systemDefault()
            )
        } else {
            now
        }

        val nextTime = getNextTime(
            alarm = alarm,
            group = group,
            referenceTime = referenceTime
        )

        if (nextTime == null) {
            Log.e(TAG, "Could not find next alarm time.")
            return
        }

        val triggerTime = nextTime
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        Log.d(TAG, "Scheduling alarm for: $nextTime")

        try {
            getManager(context).setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent(context, alarm.id)
            )

            Log.d(TAG, "SUCCESS: Alarm scheduled!")
        } catch (e: SecurityException) {
            Log.e(TAG, "FAILED: Exact alarm permission error.", e)
        } catch (e: Exception) {
            Log.e(TAG, "FAILED to schedule alarm.", e)
        }
    }

    private fun getNextTime(
        alarm: Alarm,
        group: AlarmGroup?,
        referenceTime: LocalDateTime
    ): LocalDateTime? {

        val referenceDate = referenceTime.toLocalDate()

        if (alarm.repeatDays.isEmpty()) {
            val candidate = referenceDate.atTime(
                alarm.hour,
                alarm.minute
            )

            val result = if (candidate.isAfter(referenceTime)) {
                candidate
            } else {
                referenceDate.plusDays(1).atTime(
                    alarm.hour,
                    alarm.minute
                )
            }

            if (result.toLocalDate().toString() in
                group?.disabledDates.orEmpty()
            ) {
                return null
            }

            return result
        }

        for (i in 0..14) {
            val date = referenceDate.plusDays(i.toLong())

            if (date.dayOfWeek.value !in alarm.repeatDays) continue

            if (date.toString() in group?.disabledDates.orEmpty()) {
                continue
            }

            val candidate = date.atTime(
                alarm.hour,
                alarm.minute
            )

            if (candidate.isAfter(referenceTime)) {
                return candidate
            }
        }

        return null
    }

    fun cancel(context: Context, alarmId: String) {
        val pendingIntent = pendingIntent(context, alarmId)
        getManager(context).cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun scheduleSnooze(
        context: Context,
        alarm: Alarm,
        minutes: Int = 5
    ) {
        if (!hasExactAlarmPermission(context)) {
            Log.e(TAG, "Cannot snooze: exact alarm permission missing.")
            return
        }

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("alarmId", alarm.id)
            action = "com.nyp.scaffoldingapp.SNOOZE"
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarm.id.hashCode() + 10000,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        try {
            getManager(context).setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                System.currentTimeMillis() + minutes * 60 * 1000L,
                pendingIntent
            )

            Log.d(TAG, "Snooze scheduled for $minutes minutes.")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule snooze.", e)
        }
    }

    fun refreshAll(context: Context) {
        val alarms = AlarmRepository.getAlarms(context)

        Log.d(TAG, "Refreshing ${alarms.size} alarms.")

        alarms.forEach { alarm ->
            schedule(context, alarm)
        }
    }
}
