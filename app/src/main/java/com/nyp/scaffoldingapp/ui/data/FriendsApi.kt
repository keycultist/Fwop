package com.nyp.scaffoldingapp.ui.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

// The data layer for the Friends tab: the only code here that touches the network.
// The ViewModel calls FriendsApi.fetchFriends() and never sees a URL.
object FriendsApi {
    // Our own endpoint made on mockapi.dog. A copy of the JSON is kept in api/friends.json
    private const val ENDPOINT = "https://ynurls.mockapi.dog/"
    private const val TIMEOUT_MS = 10_000

    // suspend: this can pause while waiting for the server.
    // Dispatchers.IO: the network call runs off the main thread, so the screen keeps drawing.
    suspend fun fetchFriends(): List<Friend> = withContext(Dispatchers.IO) {
        val connection = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS   // time allowed to reach the server
            readTimeout = TIMEOUT_MS      // time allowed to wait for the reply
        }
        try {
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            parse(body)
        } finally {
            connection.disconnect()
        }
    }

    // The endpoint returns a JSON array of friends, so we read it one object at a time
    private fun parse(body: String): List<Friend> {
        val array = JSONArray(body)
        val friends = mutableListOf<Friend>()
        for (i in 0 until array.length()) {
            val json = array.getJSONObject(i)
            friends.add(
                Friend(
                    id = json.getInt("id"),
                    name = json.getString("name"),
                    email = json.getString("email"),
                    city = json.getString("city"),
                    points = json.getInt("points")
                )
            )
        }
        return friends
    }
}