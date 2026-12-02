package com.nyp.scaffoldingapp.ui.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.LocalTime

class FriendCalendarRepository {

    private val baseUrl = "https://jsonplaceholder.typicode.com"
    private val friendIds = listOf(1, 2, 3)

    suspend fun fetchFriendTasks(): List<Task> = coroutineScope {
        // runs both at same time
        val usersJson = async { get("$baseUrl/users?" + friendIds.joinToString("&") { "id=$it" }) }
        val todosJson = async { get("$baseUrl/todos?" + friendIds.joinToString("&") { "userId=$it" }) }

        try {
            parse(JSONArray(usersJson.await()), JSONArray(todosJson.await()))
        } catch (e: JSONException) {
            throw IOException("Unexpected response from server", e)
        }
    }

    private fun parse(users: JSONArray, todos: JSONArray): List<Task> {
        val names = (0 until users.length())
            .map { users.getJSONObject(it) }
            .associate { it.getInt("id") to it.getString("name").substringBefore(' ') }

        val month = LocalDate.now().withDayOfMonth(1)

        return (0 until todos.length())
            .map { todos.getJSONObject(it) }
            .groupBy { it.getInt("userId") }
            .flatMap { (_, list) -> list.take(4) }         // 4 tasks per friend
            .map { todo ->
                val id = todo.getInt("id")
                Task(
                    id = "friend-$id",
                    title = todo.getString("title").replaceFirstChar { it.uppercase() },
                    // api doesnt have dates so i draw from todo thing
                    date = month.plusDays((id % 28).toLong()),
                    startTime = LocalTime.of(8 + id % 10, 0),
                    durationMinutes = listOf(30, 60, 90)[id % 3],
                    ownerName = names[todo.getInt("userId")] ?: "Friend"
                )
            }
    }

    // blocks get and runs on io constrictor
    private suspend fun get(url: String): String = withContext(Dispatchers.IO) {
        val conn = URL(url).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 3_000
            conn.readTimeout = 3_000
            if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("Server returned ${conn.responseCode}")
            }
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }
}