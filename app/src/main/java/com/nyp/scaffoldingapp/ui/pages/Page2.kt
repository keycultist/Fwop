
package com.nyp.scaffoldingapp.ui.pages

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nyp.scaffoldingapp.alarms.*
import java.time.LocalDate
import java.time.LocalDateTime

private val weekdays = listOf(
    "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"
)

@Composable
fun Page2() {

    val context = LocalContext.current

    var refreshKey by remember { mutableIntStateOf(0) }

    val alarms = remember(refreshKey) {
        AlarmRepository.getAlarms(context)
    }

    val groups = remember(refreshKey) {
        AlarmRepository.getGroups(context)
    }

    var openedGroupId by remember {
        mutableStateOf<String?>(null)
    }

    var editingAlarm by remember {
        mutableStateOf<Alarm?>(null)
    }

    var showAlarmDialog by remember {
        mutableStateOf(false)
    }

    var showGroupDialog by remember {
        mutableStateOf(false)
    }

    var showAddExistingDialog by remember {
        mutableStateOf(false)
    }

    var groupToDelete by remember {
        mutableStateOf<AlarmGroup?>(null)
    }

    var alarmToDelete by remember {
        mutableStateOf<Alarm?>(null)
    }

    // Reload saved data after changes
    fun refresh() {
        refreshKey++
    }

    // Save an alarm and update its scheduled time
    fun saveAlarm(alarm: Alarm) {

        val current = AlarmRepository.getAlarms(context)

        val updated = if (current.any { it.id == alarm.id }) {
            current.map {
                if (it.id == alarm.id) alarm else it
            }
        } else {
            current + alarm
        }

        AlarmRepository.saveAlarms(context, updated)

        AlarmScheduler.schedule(context, alarm)

        refresh()
    }

    // Delete an alarm
    fun deleteAlarm(alarm: Alarm) {

        AlarmScheduler.cancel(context, alarm.id)

        val updated = AlarmRepository.getAlarms(context)
            .filterNot { it.id == alarm.id }

        AlarmRepository.saveAlarms(context, updated)

        refresh()
    }

    // Save a group
    fun saveGroup(group: AlarmGroup) {

        val current = AlarmRepository.getGroups(context)

        val updated = if (current.any { it.id == group.id }) {
            current.map {
                if (it.id == group.id) group else it
            }
        } else {
            current + group
        }

        AlarmRepository.saveGroups(context, updated)

        AlarmScheduler.refreshAll(context)

        refresh()
    }

    // Delete group but keep its alarms
    fun deleteGroup(group: AlarmGroup) {

        val currentAlarms = AlarmRepository.getAlarms(context)

        val updatedAlarms = currentAlarms.map { alarm ->
            if (alarm.groupId == group.id) {
                alarm.copy(groupId = null)
            } else {
                alarm
            }
        }

        AlarmRepository.saveAlarms(context, updatedAlarms)

        val updatedGroups = AlarmRepository.getGroups(context)
            .filterNot { it.id == group.id }

        AlarmRepository.saveGroups(context, updatedGroups)

        AlarmScheduler.refreshAll(context)

        openedGroupId = null

        refresh()
    }

    // Find currently opened group
    val openedGroup = groups.find {
        it.id == openedGroupId
    }

    val ungroupedAlarms = alarms.filter {
        it.groupId == null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // =====================================
        // GROUP OPENED SCREEN
        // =====================================

        if (openedGroup != null) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                TextButton(
                    onClick = {
                        openedGroupId = null
                    }
                ) {
                    Text("← Back")
                }

                Text(
                    openedGroup.name,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f)
                )

                TextButton(
                    onClick = {
                        showAddExistingDialog = true
                    }
                ) {
                    Text("+")
                }
            }

            Spacer(Modifier.height(12.dp))

            // Group pause / resume
            val isPaused = openedGroup.pausedUntil != null &&
                    openedGroup.pausedUntil > System.currentTimeMillis()

            OutlinedButton(
                onClick = {

                    val updated = openedGroup.copy(
                        pausedUntil = if (isPaused) {
                            null
                        } else {
                            System.currentTimeMillis() +
                                    7L * 24 * 60 * 60 * 1000
                        }
                    )

                    saveGroup(updated)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (isPaused) {
                        "Resume Group"
                    } else {
                        "Pause Group for 1 Week"
                    }
                )
            }

            // Group enable / disable
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Group Enabled",
                    modifier = Modifier.weight(1f)
                )

                Switch(
                    checked = openedGroup.enabled,
                    onCheckedChange = { enabled ->
                        saveGroup(
                            openedGroup.copy(enabled = enabled)
                        )
                    }
                )
            }

            // Skip dates
            OutlinedButton(
                onClick = {

                    val today = LocalDate.now()

                    DatePickerDialog(
                        context,
                        { _, year, month, day ->

                            val date = LocalDate.of(
                                year,
                                month + 1,
                                day
                            ).toString()

                            val newDates =
                                if (date in openedGroup.disabledDates) {
                                    openedGroup.disabledDates - date
                                } else {
                                    openedGroup.disabledDates + date
                                }

                            saveGroup(
                                openedGroup.copy(
                                    disabledDates = newDates
                                )
                            )
                        },
                        today.year,
                        today.monthValue - 1,
                        today.dayOfMonth
                    ).show()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Skip / Unskip a Date")
            }

            if (openedGroup.disabledDates.isNotEmpty()) {

                Text(
                    "Skipped dates:",
                    style = MaterialTheme.typography.titleSmall
                )

                openedGroup.disabledDates.sorted().forEach { date ->

                    Text(
                        date,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            HorizontalDivider()

            // Add alarm into group
            Button(
                onClick = {
                    showAddExistingDialog = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ Add Existing Alarm")
            }

            // Group alarms
            val groupAlarms = alarms.filter {
                it.groupId == openedGroup.id
            }

            if (groupAlarms.isEmpty()) {

                Text(
                    "No alarms in this group yet.",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

            } else {

                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {

                    items(
                        groupAlarms,
                        key = { it.id }
                    ) { alarm ->

                        AlarmCard(
                            alarm = alarm,
                            onToggle = { enabled ->
                                saveAlarm(
                                    alarm.copy(enabled = enabled)
                                )
                            },
                            onEdit = {
                                editingAlarm = alarm
                                showAlarmDialog = true
                            },
                            onDelete = {
                                alarmToDelete = alarm
                            },
                            onRemoveFromGroup = {
                                saveAlarm(
                                    alarm.copy(groupId = null)
                                )
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Delete group
            OutlinedButton(
                onClick = {
                    groupToDelete = openedGroup
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Delete Group")
            }

        } else {

            // =====================================
            // MAIN ALARM SCREEN
            // =====================================

            Text(
                "Alarms",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(Modifier.height(12.dp))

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
                    Text("+ Alarm")
                }

                OutlinedButton(
                    onClick = {
                        showGroupDialog = true
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+ Group")
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "My Groups",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(8.dp))

            if (groups.isEmpty()) {

                Text(
                    "No groups created yet.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

            } else {

                groups.forEach { group ->

                    val count = alarms.count {
                        it.groupId == group.id
                    }

                    val paused = group.pausedUntil != null &&
                            group.pausedUntil > System.currentTimeMillis()

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    "📁 ${group.name}",
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    "$count alarms" +
                                            if (!group.enabled) " • Disabled"
                                            else if (paused) " • Paused"
                                            else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            TextButton(
                                onClick = {
                                    openedGroupId = group.id
                                }
                            ) {
                                Text("Open →")
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            HorizontalDivider()

            Spacer(Modifier.height(12.dp))

            Text(
                "Other Alarms",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(8.dp))

            if (ungroupedAlarms.isEmpty()) {

                Text(
                    "No individual alarms.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

            } else {

                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {

                    items(
                        ungroupedAlarms,
                        key = { it.id }
                    ) { alarm ->

                        AlarmCard(
                            alarm = alarm,
                            onToggle = { enabled ->
                                saveAlarm(
                                    alarm.copy(enabled = enabled)
                                )
                            },
                            onEdit = {
                                editingAlarm = alarm
                                showAlarmDialog = true
                            },
                            onDelete = {
                                alarmToDelete = alarm
                            }
                        )
                    }
                }
            }
        }
    }

    // =====================================
    // CREATE / EDIT ALARM DIALOG
    // =====================================

    if (showAlarmDialog) {

        key(editingAlarm?.id ?: "new") {

            AlarmEditorDialog(
                initial = editingAlarm,
                onDismiss = {
                    showAlarmDialog = false
                },
                onConfirm = { alarm ->

                    saveAlarm(alarm)

                    showAlarmDialog = false
                    editingAlarm = null
                }
            )
        }
    }

    // =====================================
    // CREATE GROUP DIALOG
    // =====================================

    if (showGroupDialog) {

        var groupName by remember {
            mutableStateOf("")
        }

        AlertDialog(
            onDismissRequest = {
                showGroupDialog = false
            },

            title = {
                Text("Create Group")
            },

            text = {
                OutlinedTextField(
                    value = groupName,
                    onValueChange = {
                        groupName = it
                    },
                    label = {
                        Text("Group Name")
                    },
                    singleLine = true
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {

                        if (groupName.isNotBlank()) {

                            saveGroup(
                                AlarmGroup(
                                    name = groupName.trim()
                                )
                            )

                            showGroupDialog = false
                        }
                    },
                    enabled = groupName.isNotBlank()
                ) {
                    Text("Create")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showGroupDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // =====================================
    // ADD EXISTING ALARMS TO GROUP
    // =====================================

    if (showAddExistingDialog && openedGroup != null) {

        AddExistingAlarmsDialog(
            group = openedGroup,
            alarms = alarms,
            onDismiss = {
                showAddExistingDialog = false
            },
            onConfirm = { selectedIds ->

                val updated = alarms.map { alarm ->

                    if (alarm.id in selectedIds) {
                        alarm.copy(groupId = openedGroup.id)
                    } else {
                        alarm
                    }
                }

                AlarmRepository.saveAlarms(context, updated)

                AlarmScheduler.refreshAll(context)

                refresh()

                showAddExistingDialog = false
            }
        )
    }

    // =====================================
    // DELETE GROUP CONFIRMATION
    // =====================================

    groupToDelete?.let { group ->

        AlertDialog(
            onDismissRequest = {
                groupToDelete = null
            },

            title = {
                Text("Delete ${group.name}?")
            },

            text = {
                Text(
                    "The group will be deleted, but all alarms inside " +
                            "will be kept and moved to Other Alarms."
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        deleteGroup(group)
                        groupToDelete = null
                    }
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        groupToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // =====================================
    // DELETE ALARM CONFIRMATION
    // =====================================

    alarmToDelete?.let { alarm ->

        AlertDialog(
            onDismissRequest = {
                alarmToDelete = null
            },

            title = {
                Text("Delete Alarm?")
            },

            text = {
                Text("Delete '${alarm.name}' permanently?")
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        deleteAlarm(alarm)
                        alarmToDelete = null
                    }
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        alarmToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}


// =========================================
// ALARM CARD
// =========================================

@Composable
private fun AlarmCard(
    alarm: Alarm,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onRemoveFromGroup: (() -> Unit)? = null
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
    ) {

        Column(
            modifier = Modifier.padding(14.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        alarm.name,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        String.format(
                            "%02d:%02d",
                            alarm.hour,
                            alarm.minute
                        ),
                        fontSize = 28.sp,
                        color = if (alarm.enabled)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Switch(
                    checked = alarm.enabled,
                    onCheckedChange = onToggle
                )
            }

            if (alarm.description.isNotBlank()) {

                Text(
                    alarm.description,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                if (alarm.repeatDays.isEmpty()) {
                    "No repeat days"
                } else {
                    weekdays.filterIndexed { index, _ ->
                        index + 1 in alarm.repeatDays
                    }.joinToString(" • ")
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {

                if (onRemoveFromGroup != null) {

                    TextButton(
                        onClick = onRemoveFromGroup
                    ) {
                        Text("Remove from Group")
                    }
                }

                TextButton(
                    onClick = onEdit
                ) {
                    Text("Edit")
                }

                TextButton(
                    onClick = onDelete
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}


// =========================================
// ALARM CREATION / EDITING DIALOG
// =========================================

@Composable
private fun AlarmEditorDialog(
    initial: Alarm?,
    onDismiss: () -> Unit,
    onConfirm: (Alarm) -> Unit
) {

    val context = LocalContext.current

    var name by remember {
        mutableStateOf(initial?.name ?: "")
    }

    var description by remember {
        mutableStateOf(initial?.description ?: "")
    }

    var hour by remember {
        mutableIntStateOf(initial?.hour ?: 7)
    }

    var minute by remember {
        mutableIntStateOf(initial?.minute ?: 0)
    }

    var repeatDays by remember {
        mutableStateOf(initial?.repeatDays ?: emptySet())
    }

    var enabled by remember {
        mutableStateOf(initial?.enabled ?: true)
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text(
                if (initial == null) "Create Alarm"
                else "Edit Alarm"
            )
        },

        text = {

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                    },
                    label = {
                        Text("Alarm Name")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                    },
                    label = {
                        Text("Description (Optional)")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // Time selection
                OutlinedButton(
                    onClick = {

                        TimePickerDialog(
                            context,
                            { _, selectedHour, selectedMinute ->

                                hour = selectedHour
                                minute = selectedMinute
                            },
                            hour,
                            minute,
                            true
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        String.format(
                            "%02d:%02d",
                            hour,
                            minute
                        ),
                        fontSize = 24.sp
                    )
                }

                Text(
                    "Repeat Days",
                    style = MaterialTheme.typography.titleSmall
                )

                // Horizontal weekday selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {

                    weekdays.forEachIndexed { index, day ->

                        val dayNumber = index + 1
                        val selected = dayNumber in repeatDays

                        FilterChip(
                            selected = selected,
                            onClick = {

                                repeatDays =
                                    if (selected) {
                                        repeatDays - dayNumber
                                    } else {
                                        repeatDays + dayNumber
                                    }
                            },
                            label = {
                                Text(day)
                            }
                        )
                    }
                }

                Text(
                    "Leave all days unselected for a one-time alarm.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        "Alarm Enabled",
                        modifier = Modifier.weight(1f)
                    )

                    Switch(
                        checked = enabled,
                        onCheckedChange = {
                            enabled = it
                        }
                    )
                }
            }
        },

        confirmButton = {

            TextButton(
                onClick = {

                    if (name.isNotBlank()) {

                        onConfirm(
                            Alarm(
                                id = initial?.id
                                    ?: java.util.UUID.randomUUID().toString(),

                                name = name.trim(),
                                description = description.trim(),
                                hour = hour,
                                minute = minute,
                                repeatDays = repeatDays,
                                enabled = enabled,

                                // Groups are assigned separately.
                                groupId = initial?.groupId
                            )
                        )
                    }
                },
                enabled = name.isNotBlank()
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


// =========================================
// ADD EXISTING ALARMS DIALOG
// =========================================

@Composable
private fun AddExistingAlarmsDialog(
    group: AlarmGroup,
    alarms: List<Alarm>,
    onDismiss: () -> Unit,
    onConfirm: (Set<String>) -> Unit
) {

    val availableAlarms = alarms.filter {
        it.groupId != group.id
    }

    var selectedIds by remember(group.id) {
        mutableStateOf(emptySet<String>())
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text("Add Alarms to ${group.name}")
        },

        text = {

            if (availableAlarms.isEmpty()) {

                Text("There are no other alarms to add.")

            } else {

                Column(
                    modifier = Modifier.heightIn(max = 400.dp)
                ) {

                    LazyColumn {

                        items(
                            availableAlarms,
                            key = { it.id }
                        ) { alarm ->

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Checkbox(
                                    checked = alarm.id in selectedIds,
                                    onCheckedChange = { checked ->

                                        selectedIds =
                                            if (checked) {
                                                selectedIds + alarm.id
                                            } else {
                                                selectedIds - alarm.id
                                            }
                                    }
                                )

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text(alarm.name)

                                    Text(
                                        String.format(
                                            "%02d:%02d",
                                            alarm.hour,
                                            alarm.minute
                                        ),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },

        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(selectedIds)
                },
                enabled = selectedIds.isNotEmpty()
            ) {
                Text("Add Selected")
            }
        },

        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
