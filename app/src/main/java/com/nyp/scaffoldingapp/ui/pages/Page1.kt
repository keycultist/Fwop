package com.nyp.scaffoldingapp.ui.pages

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.scaffoldingapp.reminders.ReminderScheduler
import com.nyp.scaffoldingapp.ui.components.*
import com.nyp.scaffoldingapp.ui.data.Task
import com.nyp.scaffoldingapp.ui.data.TaskRepository
import com.nyp.scaffoldingapp.ui.viewmodels.CalendarSyncViewModel
import com.nyp.scaffoldingapp.ui.viewmodels.SyncState
import java.time.LocalDate

@Composable
fun Page1() {
    CalendarPage()
}

@Composable
fun CalendarPage() {
    val context = LocalContext.current
    val today = LocalDate.now()
    var displayedMonth by remember { mutableStateOf(today.withDayOfMonth(1)) }
    var selectedDate by remember { mutableStateOf(today) }

    val syncViewModel: CalendarSyncViewModel = viewModel()
    val syncState by syncViewModel.state.collectAsState()
    val friendTasks = (syncState as? SyncState.Success)?.friendTasks.orEmpty()

    var showDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<Task?>(null) }

    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Points: ${TaskRepository.totalPoints}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.End)
            )

            SyncStatusBar(state = syncState, onSync = { syncViewModel.sync() })

            CalendarHeader(
                month = displayedMonth,
                onPrev = { displayedMonth = displayedMonth.minusMonths(1) },
                onNext = { displayedMonth = displayedMonth.plusMonths(1) }
            )
            Spacer(Modifier.height(12.dp))

            CalendarGrid(
                month = displayedMonth,
                selectedDate = selectedDate,
                datesWithTasks = TaskRepository.datesWithTasks() + friendTasks.map { it.date },
                onDateClick = { selectedDate = it }
            )

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text(
                "Tasks on $selectedDate",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.Start)
            )

            TaskList(
                tasks = (TaskRepository.tasksFor(selectedDate) +
                        friendTasks.filter { it.date == selectedDate }).sortedBy { it.startTime },
                onToggle = { t ->
                    TaskRepository.toggleDone(t.id)?.let { ReminderScheduler.schedule(context, it) }
                },
                onEdit = { editingTask = it; showDialog = true },
                onDelete = { t ->
                    ReminderScheduler.cancel(context, t.id)
                    TaskRepository.delete(t.id)
                },
                modifier = Modifier.weight(1f)
            )
        }

        FloatingActionButton(
            onClick = { editingTask = null; showDialog = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp)
        ) { Icon(Icons.Default.Add, contentDescription = "Add task") }
    }

    if (showDialog) {
        TaskDialog(
            initial = editingTask,
            onDismiss = { showDialog = false },
            onConfirm = { title, desc, start, duration, reminder ->
                val existing = editingTask
                val saved = if (existing == null) {
                    Task(
                        title = title, description = desc, date = selectedDate,
                        startTime = start, durationMinutes = duration,
                        reminderMinutesBefore = reminder
                    ).also { TaskRepository.add(it) }
                } else {
                    existing.copy(
                        title = title, description = desc,
                        startTime = start, durationMinutes = duration,
                        reminderMinutesBefore = reminder
                    ).also { TaskRepository.update(it) }
                }
                if (reminder != null) ensureNotificationPermission()
                ReminderScheduler.schedule(context, saved)
                showDialog = false
            }
        )
    }
}