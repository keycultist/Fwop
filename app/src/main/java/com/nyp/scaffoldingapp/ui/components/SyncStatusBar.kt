package com.nyp.scaffoldingapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nyp.scaffoldingapp.ui.viewmodels.SyncState
import java.time.format.DateTimeFormatter

@Composable
fun SyncStatusBar(state: SyncState, onSync: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (state is SyncState.Loading) {
            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
        }

        val text = when (state) {
            SyncState.Idle -> "Friends' calendars not synced"
            SyncState.Loading -> "Syncing with friends…"
            is SyncState.Success -> {
                val n = state.friendTasks.mapNotNull { it.ownerName }.distinct().size
                "Synced $n friends · ${state.syncedAt.format(DateTimeFormatter.ofPattern("h:mm a"))}"
            }
            is SyncState.Error -> state.message
        }
        Text(
            text,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = if (state is SyncState.Error) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurface
        )

        if (state is SyncState.Error) {
            TextButton(onClick = onSync) { Text("Retry") }
        } else {
            IconButton(onClick = onSync, enabled = state !is SyncState.Loading) {
                Icon(Icons.Default.Refresh, contentDescription = "Sync friends' calendars")
            }
        }
    }
}