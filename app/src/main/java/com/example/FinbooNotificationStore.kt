package com.example

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class ScheduledNotificationEvent(
    val key: String,
    val title: String,
    val body: String,
    val date: String,
    val cardSettingId: String
)

object FinbooNotificationStore {
    private const val PREFS_NAME = "finboo_notification_schedule_prefs"
    private const val KEY_ENABLED = "notify_enabled"
    private const val KEY_EVENTS_JSON = "scheduled_events_json"
    private const val KEY_SENT_KEYS_JSON = "sent_event_keys_json"

    fun syncSchedule(
        context: Context,
        eventsJson: String,
        enabled: Boolean,
        sentKeysJson: String?
    ) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val mergedSent = getSentKeys(context).toMutableSet()

        if (!sentKeysJson.isNullOrBlank()) {
            try {
                val arr = JSONArray(sentKeysJson)
                for (i in 0 until arr.length()) {
                    val key = arr.optString(i)
                    if (key.isNotBlank()) mergedSent.add(key)
                }
            } catch (_: Exception) {
                try {
                    val obj = JSONObject(sentKeysJson)
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        if (key.isNotBlank()) mergedSent.add(key)
                    }
                } catch (_: Exception) {
                    // Ignore malformed sent keys
                }
            }
        }

        // Keep the sent set bounded
        val trimmedSent = JSONArray()
        mergedSent.toList().takeLast(500).forEach { trimmedSent.put(it) }

        val validEvents = try {
            JSONArray(eventsJson).toString()
        } catch (_: Exception) {
            "[]"
        }

        prefs.edit()
            .putBoolean(KEY_ENABLED, enabled)
            .putString(KEY_EVENTS_JSON, validEvents)
            .putString(KEY_SENT_KEYS_JSON, trimmedSent.toString())
            .apply()
    }

    fun isEnabled(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_ENABLED, false)
    }

    fun getScheduledEvents(context: Context): List<ScheduledNotificationEvent> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_EVENTS_JSON, "[]") ?: "[]"
        val result = mutableListOf<ScheduledNotificationEvent>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val key = obj.optString("key")
                val date = obj.optString("date")
                if (key.isBlank() || date.isBlank()) continue
                result.add(
                    ScheduledNotificationEvent(
                        key = key,
                        title = obj.optString("title", "Finboo"),
                        body = obj.optString("body", ""),
                        date = date,
                        cardSettingId = obj.optString("csId", "")
                    )
                )
            }
        } catch (_: Exception) {
            return emptyList()
        }
        return result
    }

    fun getScheduledCountForFuture(context: Context, todayDate: String): Int {
        val sent = getSentKeys(context)
        return getScheduledEvents(context).count { it.date >= todayDate && !sent.contains(it.key) }
    }

    fun getSentKeys(context: Context): Set<String> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_SENT_KEYS_JSON, "[]") ?: "[]"
        val set = LinkedHashSet<String>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val key = arr.optString(i)
                if (key.isNotBlank()) set.add(key)
            }
        } catch (_: Exception) {
            return emptySet()
        }
        return set
    }

    fun markSent(context: Context, key: String) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = getSentKeys(context).toMutableSet()
        current.add(key)
        val out = JSONArray()
        current.toList().takeLast(500).forEach { out.put(it) }
        prefs.edit().putString(KEY_SENT_KEYS_JSON, out.toString()).apply()
    }
}
