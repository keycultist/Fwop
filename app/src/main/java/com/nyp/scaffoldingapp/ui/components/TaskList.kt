package com.nyp.scaffoldingapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nyp.scaffoldingapp.ui.data.Task

@Composable
fun TaskList(
    tasks: List<Task>,
    onToggle: (Task) -> Unit,
    onEdit: (Task) -> Unit,
    onDelete: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    if (tasks.isEmpty()) {
        Text("No tasks for this day", modifier = modifier.padding(16.dp))
        return
    }
    LazyColumn(modifier) {
        items(tasks, key = { it.id }) { task ->
            TaskCard(
                task = task,
                onToggle = { onToggle(task) },
                onEdit = { onEdit(task) },
                onDelete = { onDelete(task) }
            )
        }
    }
}