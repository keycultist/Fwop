package com.nyp.scaffoldingapp.ui.data

import androidx.compose.runtime.mutableStateListOf
import java.time.LocalDate
import java.time.LocalDateTime

object TaskRepository {
    private val _tasks = mutableStateListOf<Task>()
    val tasks: List<Task> get() = _tasks

    val totalPoints: Int get() = _tasks.sumOf { it.pointsAwarded }

    fun tasksFor(date: LocalDate) =
        _tasks.filter { it.date == date }.sortedBy { it.startTime }

    fun datesWithTasks(): Set<LocalDate> = _tasks.map { it.date }.toSet()

    fun add(task: Task) { _tasks.add(task) }

    fun update(task: Task) {
        val i = _tasks.indexOfFirst { it.id == task.id }
        if (i >= 0) _tasks[i] = task
    }

    fun delete(id: String) { _tasks.removeAll { it.id == id } }

    /** Returns the updated task so the caller can reschedule/cancel its reminder. */
    fun toggleDone(id: String): Task? {
        val i = _tasks.indexOfFirst { it.id == id }
        if (i < 0) return null
        val t = _tasks[i]
        val updated = if (t.isDone) {
            t.copy(isDone = false, completedAt = null, pointsAwarded = 0)
        } else {
            val now = LocalDateTime.now()
            t.copy(
                isDone = true,
                completedAt = now,
                pointsAwarded = PointsCalculator.pointsFor(t, now)
            )
        }
        _tasks[i] = updated
        return updated
    }
}