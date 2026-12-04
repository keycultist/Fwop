package com.nyp.scaffoldingapp.ui.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

object FriendsApi {
    private const val ENDPOINT = "https://jsonplaceholder.typicode.com/users"
    private const val TIMEOUT_MS = 10_000

    suspend fun fetchFriends(): List<Friend> = withContext(Dispatchers.IO) {
        val connection = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
        }
        try {
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            parse(body)
        } finally {
            connection.disconnect()
        }
    }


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
                    city = json.getJSONObject("address").getString("city")
                )
            )
        }
        return friends
    }
}