package com.nyp.scaffoldingapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
fun CalendarGrid(
    month: LocalDate,                 // first day of displayed month
    selectedDate: LocalDate,
    datesWithTasks: Set<LocalDate>,
    onDateClick: (LocalDate) -> Unit
) {
    Row(Modifier.fillMaxWidth()) {
        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { Text(it) }
        }
    }
    Spacer(Modifier.height(8.dp))

    val firstDay = month.dayOfWeek.value % 7
    val daysInMonth = month.lengthOfMonth()
    val totalCells = ((firstDay + daysInMonth + 6) / 7) * 7

    Column {
        for (week in 0 until totalCells / 7) {
            Row(Modifier.fillMaxWidth()) {
                for (day in 0..6) {
                    val dayNum = week * 7 + day - firstDay + 1
                    val inMonth = dayNum in 1..daysInMonth
                    val date = if (inMonth) month.withDayOfMonth(dayNum) else null
                    val isSelected = date == selectedDate

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface
                            )
                            .then(if (date != null) Modifier.clickable { onDateClick(date) } else Modifier),
                        contentAlignment = Alignment.Center
                    ) {
                        if (date != null) {
                            Text(dayNum.toString())
                            if (date in datesWithTasks) {
                                Box(
                                    Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 4.dp)
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}