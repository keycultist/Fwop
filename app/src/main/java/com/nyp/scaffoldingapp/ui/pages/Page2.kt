
package com.nyp.scaffoldingapp.ui.pages

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.nyp.scaffoldingapp.alarms.*
import java.util.Calendar

private val weekDays = listOf(
    "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"
)

@Composable
fun Page2() {

    val context = LocalContext.current

    var alarms by remember {
        mutableStateOf(AlarmRepository.getAlarms(context))
    }

    var groups by remember {
        mutableStateOf(AlarmRepository.getGroups(context))
    }

    var showAlarmDialog by remember { mutableStateOf(false) }
    var showGroupDialog by remember { mutableStateOf(false) }

    var editingAlarm by remember { mutableStateOf<Alarm?>(null) }

    fun refresh() {
        alarms = AlarmRepository.getAlarms(context)
        groups = AlarmRepository.getGroups(context)
    }

    fun saveAlarm(alarm: Alarm) {
        val updated = if (alarms.any { it.id == alarm.id }) {
            alarms.map { if (it.id == alarm.id) alarm else it }
        } else {
            alarms + alarm
        }

        AlarmRepository.saveAlarms(context, updated)
        refresh()
        AlarmScheduler.schedule(context, alarm)
    }

    fun toggleAlarm(alarm: Alarm) {
        val updated = alarm.copy(enabled = !alarm.enabled)

        AlarmRepository.saveAlarms(
            context,
            alarms.map { if (it.id == alarm.id) updated else it }
        )

        if (updated.enabled) {
            AlarmScheduler.schedule(context, updated)
        } else {
            AlarmScheduler.cancel(context, alarm.id)
        }

        refresh()
    }

    fun toggleGroup(group: AlarmGroup) {
        val updated = group.copy(enabled = !group.enabled)

        AlarmRepository.saveGroups(
            context,
            groups.map { if (it.id == group.id) updated else it }
        )

        refresh()
        AlarmScheduler.refreshAll(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Alarms",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    "Manage your alarms and schedules",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                Icons.Default.Alarm,
                contentDescription = "Alarm"
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    editingAlarm = null
                    showAlarmDialog = true
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Add Alarm")
            }

            OutlinedButton(
                onClick = { showGroupDialog = true },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Add Group")
            }
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {

            // Alarm groups
            items(groups, key = { it.id }) { group ->

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                group.name,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )

                            Switch(
                                checked = group.enabled,
                                onCheckedChange = {
                                    toggleGroup(group)
                                }
                            )
                        }

                        val groupAlarms = alarms.filter {
                            it.groupId == group.id
                        }

                        Text(
                            "${groupAlarms.size} alarms",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedButton(
                            onClick = {
                                val updated = group.copy(
                                    pausedUntil = System.currentTimeMillis() +
                                            7L * 24 * 60 * 60 * 1000
                                )

                                AlarmRepository.saveGroups(
                                    context,
                                    groups.map {
                                        if (it.id == group.id) updated else it
                                    }
                                )

                                refresh()
                                AlarmScheduler.refreshAll(context)
                            },
                            enabled = group.enabled
                        ) {
                            Text("Pause for 1 week")
                        }

                        groupAlarms.forEach { alarm ->
                            AlarmCard(
                                alarm = alarm,
                                onToggle = { toggleAlarm(alarm) },
                                onEdit = {
                                    editingAlarm = alarm
                                    showAlarmDialog = true
                                },
                                onDelete = {
                                    AlarmScheduler.cancel(context, alarm.id)

                                    AlarmRepository.saveAlarms(
                                        context,
                                        alarms.filterNot { it.id == alarm.id }
                                    )

                                    refresh()
                                }
                            )
                        }
                    }
                }
            }

            // Individual alarms without groups
            val standaloneAlarms = alarms.filter {
                it.groupId == null ||
                        groups.none { group -> group.id == it.groupId }
            }

            if (standaloneAlarms.isNotEmpty()) {
                item {
                    Text(
                        "Other Alarms",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                items(standaloneAlarms, key = { it.id }) { alarm ->
                    AlarmCard(
                        alarm = alarm,
                        onToggle = { toggleAlarm(alarm) },
                        onEdit = {
                            editingAlarm = alarm
                            showAlarmDialog = true
                        },
                        onDelete = {
                            AlarmScheduler.cancel(context, alarm.id)

                            AlarmRepository.saveAlarms(
                                context,
                                alarms.filterNot { it.id == alarm.id }
                            )

                            refresh()
                        }
                    )
                }
            }
        }
    }

    if (showAlarmDialog) {
        AlarmDialog(
            initial = editingAlarm,
            groups = groups,
            onDismiss = { showAlarmDialog = false },
            onConfirm = {
                saveAlarm(it)
                showAlarmDialog = false
            }
        )
    }

    if (showGroupDialog) {
        var name by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showGroupDialog = false },
            title = { Text("Create Alarm Group") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Group Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (name.isNotBlank()) {
                            val group = AlarmGroup(name = name.trim())

                            AlarmRepository.saveGroups(
                                context,
                                groups + group
                            )

                            refresh()
                            showGroupDialog = false
                        }
                    }
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGroupDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun AlarmCard(
    alarm: Alarm,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    String.format("%02d:%02d", alarm.hour, alarm.minute),
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    alarm.name,
                    style = MaterialTheme.typography.titleMedium
                )

                if (alarm.description.isNotBlank()) {
                    Text(
                        alarm.description,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(
                    if (alarm.repeatDays.isEmpty()) "One time"
                    else weekDays.filterIndexed { index, _ ->
                        index + 1 in alarm.repeatDays
                    }.joinToString(", "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Switch(
                    checked = alarm.enabled,
                    onCheckedChange = { onToggle() }
                )

                IconButton(onClick = onEdit) {
                    Icon(
                        Icons.Default.Alarm,
                        contentDescription = "Edit alarm"
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete alarm"
                    )
                }
            }
        }
    }
}

@Composable
fun AlarmDialog(
    initial: Alarm?,
    groups: List<AlarmGroup>,
    onDismiss: () -> Unit,
    onConfirm: (Alarm) -> Unit
) {
    val context = LocalContext.current

    var name by remember { mutableStateOf(initial?.name ?: "") }
    var description by remember {
        mutableStateOf(initial?.description ?: "")
    }

    var hour by remember { mutableIntStateOf(initial?.hour ?: 7) }
    var minute by remember { mutableIntStateOf(initial?.minute ?: 0) }

    var selectedDays by remember {
        mutableStateOf(initial?.repeatDays ?: emptySet())
    }

    var selectedGroup by remember {
        mutableStateOf(initial?.groupId)
    }

    var groupMenuExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initial == null) "New Alarm" else "Edit Alarm")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Alarm Name") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") }
                )

                OutlinedButton(
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, h, m ->
                                hour = h
                                minute = m
                            },
                            hour,
                            minute,
                            false
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Time: ${String.format("%02d:%02d", hour, minute)}"
                    )
                }

                Text(
                    "Repeat on",
                    style = MaterialTheme.typography.titleSmall
                )

                weekDays.forEachIndexed { index, day ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = index + 1 in selectedDays,
                            onCheckedChange = { checked ->
                                selectedDays = if (checked) {
                                    selectedDays + (index + 1)
                                } else {
                                    selectedDays - (index + 1)
                                }
                            }
                        )

                        Text(day)
                    }
                }

                Text(
                    "Alarm Group",
                    style = MaterialTheme.typography.titleSmall
                )

                Box {
                    OutlinedButton(
                        onClick = { groupMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            groups.find { it.id == selectedGroup }?.name
                                ?: "No Group"
                        )
                    }

                    DropdownMenu(
                        expanded = groupMenuExpanded,
                        onDismissRequest = {
                            groupMenuExpanded = false
                        }
                    ) {
                        DropdownMenuItem(
                            text = { Text("No Group") },
                            onClick = {
                                selectedGroup = null
                                groupMenuExpanded = false
                            }
                        )

                        groups.forEach { group ->
                            DropdownMenuItem(
                                text = { Text(group.name) },
                                onClick = {
                                    selectedGroup = group.id
                                    groupMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(
                            Alarm(
                                id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                                name = name.trim(),
                                description = description,
                                hour = hour,
                                minute = minute,
                                repeatDays = selectedDays,
                                enabled = initial?.enabled ?: true,
                                groupId = selectedGroup
                            )
                        )
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
