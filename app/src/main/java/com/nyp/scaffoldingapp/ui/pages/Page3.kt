package com.nyp.scaffoldingapp.ui.pages

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.scaffoldingapp.ui.components.FriendRow
import com.nyp.scaffoldingapp.ui.data.Friend
import com.nyp.scaffoldingapp.ui.data.TaskRepository
import com.nyp.scaffoldingapp.ui.viewmodels.FriendsUiState
import com.nyp.scaffoldingapp.ui.viewmodels.FriendsViewModel


@Composable
fun Page3(modifier: Modifier = Modifier, vm: FriendsViewModel = viewModel()) {
    val state by vm.state.collectAsState()

    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var showForm by rememberSaveable { mutableStateOf(false) }

    Column(modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Friends",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { showForm = !showForm }) {
                Text(if (showForm) "Close" else "Add friend")
            }
        }

        AnimatedVisibility(visible = showForm) {
            AddFriendForm(
                name = name,
                onNameChange = { name = it },
                email = email,
                onEmailChange = { email = it },
                onAdd = {
                    vm.addFriend(name.trim(), email.trim())
                    name = ""
                    email = ""
                    showForm = false
                }
            )
        }

        Spacer(Modifier.height(8.dp))

        when (val current = state) {
            is FriendsUiState.Loading -> FriendsSkeleton()
            is FriendsUiState.Ready -> {
                val you = Friend(
                    id = 0,
                    name = "You",
                    email = "",
                    city = "Earned from your tasks",
                    points = TaskRepository.totalPoints
                )
                val everyone = listOf(you) + vm.addedFriends + current.friends
                FriendList(everyone.sortedByDescending { it.points })
            }
            is FriendsUiState.Failed -> FriendsError(current.message, onRetry = { vm.load() })
        }
    }
}

@Composable
fun AddFriendForm(
    name: String,
    onNameChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nameError = when {
        name.isEmpty() -> null
        name.trim().length < 2 -> "A name needs at least 2 letters"
        else -> null
    }
    val emailError = when {
        email.isEmpty() -> null
        email.contains(" ") -> "An email address cannot have spaces"
        !email.contains("@") -> "An email address needs an @"
        !email.substringAfter("@").contains(".") -> "Add a domain, such as .com"
        else -> null
    }
    val canAdd = name.isNotEmpty() && email.isNotEmpty() && nameError == null && emailError == null

    Column(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("Name") },
            singleLine = true,
            isError = nameError != null,
            supportingText = { nameError?.let { Text(it) } },   // message sits under the field
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("Email") },
            singleLine = true,
            isError = emailError != null,
            supportingText = { emailError?.let { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = onAdd,
            enabled = canAdd,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Add")
        }
    }
}

@Composable
private fun FriendList(friends: List<Friend>, modifier: Modifier = Modifier) {
    if (friends.isEmpty()) {
        Text(
            "No friends yet. Tap Add friend to start.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.padding(top = 32.dp)
        )
    } else {
        LazyColumn(modifier.fillMaxSize()) {
            items(friends, key = { it.id }) { friend ->
                FriendRow(friend, modifier = Modifier.animateItem())
            }
        }
    }
}

@Composable
private fun FriendsSkeleton() {
    Column {
        repeat(6) {
            Column(Modifier.padding(vertical = 12.dp)) {
                Box(
                    Modifier.height(20.dp).fillMaxWidth(0.6f)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    Modifier.height(14.dp).fillMaxWidth(0.4f)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        }
    }
}

@Composable
private fun FriendsError(message: String, onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(top = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(message, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(8.dp))
        Button(onClick = onRetry) { Text("Retry") }
    }
}

@Preview(showBackground = true)
@Composable
fun AddFriendFormPreview() {
    AddFriendForm(
        name = "Nathan",
        onNameChange = {},
        email = "nathan@gmail",
        onEmailChange = {},
        onAdd = {}
    )
}