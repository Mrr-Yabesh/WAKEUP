package com.wakeup.alarm

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class AlarmItem(
    val id: Int,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean,
    val label: String
)

object AlarmStore {
    private const val PREFS = "wakeup_alarms"
    private const val KEY = "items"

    fun all(context: Context): MutableList<AlarmItem> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, "[]") ?: "[]"
        val result = mutableListOf<AlarmItem>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                result.add(AlarmItem(
                    o.getInt("id"), o.getInt("hour"), o.getInt("minute"),
                    o.optBoolean("enabled", true), o.optString("label", "Alarm")
                ))
            }
        } catch (_: Exception) {}
        return result.sortedWith(compareBy<AlarmItem> { it.hour }.thenBy { it.minute }).toMutableList()
    }

    fun save(context: Context, alarms: List<AlarmItem>) {
        val array = JSONArray()
        alarms.forEach {
            array.put(JSONObject().apply {
                put("id", it.id); put("hour", it.hour); put("minute", it.minute)
                put("enabled", it.enabled); put("label", it.label)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, array.toString()).apply()
    }

    fun nextId(context: Context): Int = (all(context).maxOfOrNull { it.id } ?: 0) + 1
}
