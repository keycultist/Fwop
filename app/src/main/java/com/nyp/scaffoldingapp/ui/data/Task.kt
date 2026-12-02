package com.nyp.scaffoldingapp.ui.data

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val date: LocalDate,
    val startTime: LocalTime = LocalTime.of(9, 0),
    val durationMinutes: Int = 30,
    val reminderMinutesBefore: Int? = null,   // null = no reminder
    val isDone: Boolean = false,
    val completedAt: LocalDateTime? = null,
    val pointsAwarded: Int = 0,
    val ownerName: String? = null
) {
    val start: LocalDateTime get() = date.atTime(startTime)
    val end: LocalDateTime get() = start.plusMinutes(durationMinutes.toLong())
    val reminderAt: LocalDateTime?
        get() = reminderMinutesBefore?.let { start.minusMinutes(it.toLong()) }
}

fun formatDuration(minutes: Int): String = when {
    minutes < 60 -> "${minutes}m"
    minutes % 60 == 0 -> "${minutes / 60}h"
    else -> "${minutes / 60}h ${minutes % 60}m"
}