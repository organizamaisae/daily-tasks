package com.example.dailytasks

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persistencia simples em SharedPreferences (JSON).
 * Estrutura: { "MONDAY": [ {"id":"...","title":"...","done":false}, ... ], ... }
 */
class TaskStorage(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): MutableMap<String, MutableList<Task>> {
        val result = mutableMapOf<String, MutableList<Task>>()
        Days.ALL.forEach { result[it] = mutableListOf() }

        val raw = prefs.getString(KEY_TASKS, null) ?: return result

        try {
            val root = JSONObject(raw)
            for (day in Days.ALL) {
                val array = root.optJSONArray(day) ?: continue
                val list = result.getValue(day)
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "")
                    val title = obj.optString("title", "")
                    if (id.isEmpty() || title.isEmpty()) continue
                    list.add(Task(id = id, title = title, done = obj.optBoolean("done", false)))
                }
            }
        } catch (e: Exception) {
            // Dados corrompidos: ignora e recomeca vazio (nao derruba o app).
            Days.ALL.forEach { result[it] = mutableListOf() }
        }
        return result
    }

    fun save(data: Map<String, List<Task>>) {
        val root = JSONObject()
        for (day in Days.ALL) {
            val array = JSONArray()
            data[day]?.forEach { task ->
                array.put(
                    JSONObject()
                        .put("id", task.id)
                        .put("title", task.title)
                        .put("done", task.done)
                )
            }
            root.put(day, array)
        }
        prefs.edit().putString(KEY_TASKS, root.toString()).apply()
    }

    private companion object {
        const val PREFS_NAME = "daily_tasks"
        const val KEY_TASKS = "tasks_json"
    }
}