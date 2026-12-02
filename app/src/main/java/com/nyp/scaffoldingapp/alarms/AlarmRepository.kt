
package com.nyp.scaffoldingapp.alarms

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object AlarmRepository {

    private const val PREFS = "alarm_preferences"
    private const val ALARMS = "alarms"
    private const val GROUPS = "alarm_groups"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getAlarms(context: Context): List<Alarm> {
        val json = prefs(context).getString(ALARMS, "[]")
        val array = JSONArray(json)

        return (0 until array.length()).map { i ->
            val obj = array.getJSONObject(i)

            val days = obj.getJSONArray("days")
            val repeatDays = (0 until days.length())
                .map { days.getInt(it) }.toSet()

            Alarm(
                id = obj.getString("id"),
                name = obj.getString("name"),
                description = obj.optString("description"),
                hour = obj.getInt("hour"),
                minute = obj.getInt("minute"),
                repeatDays = repeatDays,
                enabled = obj.getBoolean("enabled"),
                groupId = if (obj.isNull("groupId")) null
                else obj.getString("groupId")
            )
        }
    }

    fun saveAlarms(context: Context, alarms: List<Alarm>) {
        val array = JSONArray()

        alarms.forEach { alarm ->
            val obj = JSONObject().apply {
                put("id", alarm.id)
                put("name", alarm.name)
                put("description", alarm.description)
                put("hour", alarm.hour)
                put("minute", alarm.minute)
                put("days", JSONArray(alarm.repeatDays.toList()))
                put("enabled", alarm.enabled)
                put("groupId", alarm.groupId)
            }
            array.put(obj)
        }

        prefs(context).edit()
            .putString(ALARMS, array.toString())
            .apply()
    }

    fun getGroups(context: Context): List<AlarmGroup> {
        val json = prefs(context).getString(GROUPS, "[]")
        val array = JSONArray(json)

        return (0 until array.length()).map { i ->
            val obj = array.getJSONObject(i)

            AlarmGroup(
                id = obj.getString("id"),
                name = obj.getString("name"),
                enabled = obj.getBoolean("enabled"),
                pausedUntil = if (obj.isNull("pausedUntil")) null
                else obj.getLong("pausedUntil")
            )
        }
    }

    fun saveGroups(context: Context, groups: List<AlarmGroup>) {
        val array = JSONArray()

        groups.forEach { group ->
            val obj = JSONObject().apply {
                put("id", group.id)
                put("name", group.name)
                put("enabled", group.enabled)
                put("pausedUntil", group.pausedUntil)
            }
            array.put(obj)
        }

        prefs(context).edit()
            .putString(GROUPS, array.toString())
            .apply()
    }
}
