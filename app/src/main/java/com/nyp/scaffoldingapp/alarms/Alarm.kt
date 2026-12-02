
package com.nyp.scaffoldingapp.alarms

import java.util.UUID

data class Alarm(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "New Alarm",
    val description: String = "",
    val hour: Int = 7,
    val minute: Int = 0,

    // Monday = 1, Sunday = 7
    val repeatDays: Set<Int> = emptySet(),

    val enabled: Boolean = true,
    val groupId: String? = null
)

data class AlarmGroup(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val enabled: Boolean = true,

    // Unix timestamp in milliseconds.
    // Null means the group is not paused.
    val pausedUntil: Long? = null
)
