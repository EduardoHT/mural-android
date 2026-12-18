package br.com.mural.app

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

private val Context.store by preferencesDataStore("mural")

class TaskRepository(context: Context) {
    private val store = context.applicationContext.store
    private val key = stringPreferencesKey("tasks_v1")
    val tasks = store.data.map { decode(it[key] ?: "[]") }

    suspend fun save(task: Task) {
        store.edit { preferences ->
            val tasks = decode(preferences[key] ?: "[]")
            val updated = tasks.filterNot { it.id == task.id } + task
            preferences[key] = encode(updated)
        }
    }

    private fun decode(raw: String): List<Task> {
        val array = JSONArray(raw)
        return List(array.length()) { index ->
            val item = array.getJSONObject(index)
            Task(
                id = item.getString("id"),
                title = item.getString("title"),
                project = item.optString("project"),
                due = item.optString("due").takeIf { it.isNotBlank() }?.let(LocalDate::parse),
                status = TaskStatus.valueOf(item.getString("status")),
                note = item.optString("note")
            )
        }
    }

    private fun encode(tasks: List<Task>): String = JSONArray().apply {
        tasks.forEach { task ->
            put(JSONObject().apply {
                put("id", task.id)
                put("title", task.title)
                put("project", task.project)
                put("due", task.due?.toString() ?: "")
                put("status", task.status.name)
                put("note", task.note)
            })
        }
    }.toString()
}
