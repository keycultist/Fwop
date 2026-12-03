package com.nyp.scaffoldingapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.nyp.scaffoldingapp.ui.data.Task
import com.nyp.scaffoldingapp.ui.data.formatDuration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun TaskCard(
    task: Task,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val isMine = task.ownerName == null

    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isMine) {
                Checkbox(checked = task.isDone, onCheckedChange = { onToggle() })
            } else {
                Spacer(Modifier.width(16.dp))
            }

            Column(Modifier.weight(1f)) {
                Text(
                    task.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (task.isDone) TextDecoration.LineThrough else null
                )

                task.ownerName?.let {
                    Text(
                        "$it's task",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                val fmt = DateTimeFormatter.ofPattern("h:mm a")
                Text(
                    "${task.start.format(fmt)} – ${task.end.format(fmt)} · ${formatDuration(task.durationMinutes)}",
                    style = MaterialTheme.typography.bodySmall
                )

                if (task.description.isNotBlank()) {
                    Text(task.description, style = MaterialTheme.typography.bodySmall)
                }

                // "Overdue" and points only make sense for my own tasks
                if (isMine) {
                    when {
                        task.isDone && task.pointsAwarded > 0 ->
                            Text("+${task.pointsAwarded} pts", color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelMedium)
                        task.isDone ->
                            Text("Finished late · 0 pts", style = MaterialTheme.typography.labelMedium)
                        LocalDateTime.now().isAfter(task.end) ->
                            Text("Overdue", color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            if (isMine) {
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Task options")
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("Edit") },
                            onClick = { menuOpen = false; onEdit() }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete") },
                            onClick = { menuOpen = false; onDelete() }
                        )
                    }
                }
            }
        }
    }
}