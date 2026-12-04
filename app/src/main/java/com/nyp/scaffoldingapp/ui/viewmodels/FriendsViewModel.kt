package com.nyp.scaffoldingapp.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nyp.scaffoldingapp.ui.data.Friend
import com.nyp.scaffoldingapp.ui.data.FriendsApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.net.SocketTimeoutException

sealed interface FriendsUiState {
    object Loading : FriendsUiState
    data class Ready(val friends: List<Friend>) : FriendsUiState
    data class Failed(val message: String) : FriendsUiState
}

class FriendsViewModel : ViewModel() {

    private val _state = MutableStateFlow<FriendsUiState>(FriendsUiState.Loading)
    val state: StateFlow<FriendsUiState> = _state

    var addedFriends by mutableStateOf(listOf<Friend>())

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = FriendsUiState.Loading
            try {
                _state.value = FriendsUiState.Ready(FriendsApi.fetchFriends())
            } catch (e: SocketTimeoutException) {          // 1. too slow (specific one first)
                _state.value = FriendsUiState.Failed("The server took too long to answer. Try again.")
            } catch (e: CancellationException) {           // 2. the ViewModel is closing
                throw e
            } catch (e: Exception) {                       // 3. everything else
                _state.value = FriendsUiState.Failed("No connection. Check your network and try again.")
            }
        }
    }

    fun addFriend(name: String, email: String) {
        val friend = Friend(
            id = 1000 + addedFriends.size,
            name = name,
            email = email,
            city = "Added by you"
        )
        addedFriends = listOf(friend) + addedFriends
    }
}
