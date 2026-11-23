package com.nyp.scaffoldingapp.ui.data

import java.time.LocalDateTime

object PointsCalculator {
    fun pointsFor(task: Task, completedAt: LocalDateTime): Int {
        val onTime = !completedAt.isAfter(task.end)
        if (!onTime) return 0
        return (10 + (task.durationMinutes / 15) * 2).coerceAtMost(40)
    }
}