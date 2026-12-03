
package com.nyp.scaffoldingapp.alarms

import java.util.UUID

data class Alarm(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "New Alarm",
    val description: String = "",
    val hour: Int = 7,
    val minute: Int = 0,
    val repeatDays: Set<Int> = emptySet(),
    val enabled: Boolean = true,
    val groupId: String? = null
)

data class AlarmGroup(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val enabled: Boolean = true,


    val pausedUntil: Long? = null,


    val disabledDates: Set<String> = emptySet()
)
