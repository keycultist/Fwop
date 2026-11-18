package com.nyp.scaffoldingapp.ui.pages

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.runtime.*
import java.time.LocalDate

@Composable
fun Page1() {
    CalendarPage()
}
@Composable
fun CalendarPage() {
    val currentDate = java.time.LocalDate.now()

    var displayedMonth by remember {
        mutableStateOf(currentDate.withDayOfMonth(1))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Month navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "<",
                modifier = Modifier.clickable {
                    displayedMonth = displayedMonth.minusMonths(1)
                }
            )

            Text(
                text = displayedMonth.month.name +
                        " " + displayedMonth.year,
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = ">",
                modifier = Modifier.clickable {
                    displayedMonth = displayedMonth.plusMonths(1)
                }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Weekday headers
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                .forEach { day ->
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(day)
                    }
                }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Calendar days
        val firstDay = displayedMonth.dayOfWeek.value % 7
        val daysInMonth = displayedMonth.lengthOfMonth()

        val totalCells = ((firstDay + daysInMonth + 6) / 7) * 7

        Column {
            for (week in 0 until totalCells / 7) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (day in 0..6) {
                        val date = week * 7 + day - firstDay + 1

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            if (date in 1..daysInMonth) {
                                Text(date.toString())
                            }
                        }
                    }
                }
            }
        }
    }
}
