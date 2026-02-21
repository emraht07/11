package com.example.hatirlatici

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class ReminderStorage(context: Context) {
    private val prefs = context.getSharedPreferences("reminders", Context.MODE_PRIVATE)

    fun save(reminders: List<Reminder>) {
        val array = JSONArray()
        reminders.forEach {
            array.put(
                JSONObject()
                    .put("id", it.id)
                    .put("title", it.title)
                    .put("note", it.note)
                    .put("category", it.category)
                    .put("triggerAtMillis", it.triggerAtMillis)
            )
        }
        prefs.edit().putString("list", array.toString()).apply()
    }

    fun load(): MutableList<Reminder> {
        val raw = prefs.getString("list", null) ?: return mutableListOf()
        val array = JSONArray(raw)
        val result = mutableListOf<Reminder>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            result.add(
                Reminder(
                    id = obj.getInt("id"),
                    title = obj.getString("title"),
                    note = obj.getString("note"),
                    category = obj.getString("category"),
                    triggerAtMillis = obj.getLong("triggerAtMillis")
                )
            )
        }
        return result
    }
}
