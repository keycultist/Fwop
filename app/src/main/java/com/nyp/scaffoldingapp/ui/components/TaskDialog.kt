package com.nyp.scaffoldingapp.ui.components

import android.app.TimePickerDialog
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.nyp.scaffoldingapp.ui.data.Task
import com.nyp.scaffoldingapp.ui.data.formatDuration
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDialog(
    initial: Task? = null,
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        description: String,
        startTime: LocalTime,
        durationMinutes: Int,
        reminderMinutesBefore: Int?
    ) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var startTime by remember { mutableStateOf(initial?.startTime ?: LocalTime.of(9, 0)) }
    var duration by remember { mutableStateOf(initial?.durationMinutes ?: 30) }
    var reminder by remember { mutableStateOf(initial?.reminderMinutesBefore) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New task" else "Edit task") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("Title") }, singleLine = true
                )
                OutlinedTextField(
                    value = description, onValueChange = { description = it },
                    label = { Text("Description") }
                )

                OutlinedButton(onClick = {
                    TimePickerDialog(
                        context,
                        { _, h, m -> startTime = LocalTime.of(h, m) },
                        startTime.hour, startTime.minute, false
                    ).show()
                }) {
                    Text("Start: ${startTime.format(DateTimeFormatter.ofPattern("h:mm a"))}")
                }

                Text("Duration", style = MaterialTheme.typography.labelLarge)
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(15, 30, 45, 60, 90, 120, 180).forEach { m ->
                        FilterChip(
                            selected = duration == m,
                            onClick = { duration = m },
                            label = { Text(formatDuration(m)) }
                        )
                    }
                }

                Text("Remind me", style = MaterialTheme.typography.labelLarge)
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf<Int?>(null, 0, 5, 10, 30, 60).forEach { m ->
                        FilterChip(
                            selected = reminder == m,
                            onClick = { reminder = m },
                            label = {
                                Text(
                                    when (m) {
                                        null -> "None"
                                        0 -> "At start"
                                        else -> "${formatDuration(m)} before"
                                    }
                                )
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = {
                    onConfirm(title.trim(), description.trim(), startTime, duration, reminder)
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}