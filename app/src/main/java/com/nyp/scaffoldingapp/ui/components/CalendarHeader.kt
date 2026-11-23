package com.nyp.scaffoldingapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
fun CalendarHeader(
    month: LocalDate,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("<", modifier = Modifier.clickable(onClick = onPrev).padding(12.dp))
        Text("${month.month.name} ${month.year}", style = MaterialTheme.typography.titleLarge)
        Text(">", modifier = Modifier.clickable(onClick = onNext).padding(12.dp))
    }
}