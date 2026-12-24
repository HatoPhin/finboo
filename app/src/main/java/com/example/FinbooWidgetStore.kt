package com.example

import android.content.Context

object FinbooWidgetStore {
    private const val PREFS_NAME = "finboo_widget_prefs"
    private const val KEY_SNAPSHOT_JSON = "snapshot_json"
    private const val KEY_THEME_MODE = "widget_theme_mode" // "health" (default) | "sync"
    private const val KEY_APP_THEME = "last_app_theme"     // "mono" | "nothing" | "paytent"
    private const val KEY_IS_DARK = "last_is_dark"

    const val MODE_HEALTH = "health"
    const val MODE_SYNC = "sync"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSnapshotJson(context: Context, json: String): FinbooWidgetSnapshot? {
        val parsed = FinbooWidgetSnapshot.fromJsonString(json) ?: return null
        val normalizedTheme = parsed.appTheme.lowercase().takeIf {
            it == "mono" || it == "nothing" || it == "paytent"
        } ?: "mono"
        prefs(context).edit()
            .putString(KEY_SNAPSHOT_JSON, parsed.toJsonString())
            .putString(KEY_APP_THEME, normalizedTheme)
            .putBoolean(KEY_IS_DARK, parsed.isDark)
            .apply()
        return parsed
    }

    fun getSnapshot(context: Context): FinbooWidgetSnapshot {
        val p = prefs(context)
        val raw = p.getString(KEY_SNAPSHOT_JSON, null)
        val parsed = FinbooWidgetSnapshot.fromJsonString(raw)
        if (parsed != null) return parsed
        return FinbooWidgetSnapshot(
            hasData = false,
            appTheme = p.getString(KEY_APP_THEME, "mono") ?: "mono",
            isDark = p.getBoolean(KEY_IS_DARK, false)
        )
    }

    fun getThemeMode(context: Context): String {
        val mode = prefs(context).getString(KEY_THEME_MODE, MODE_HEALTH) ?: MODE_HEALTH
        return if (mode == MODE_SYNC) MODE_SYNC else MODE_HEALTH
    }

    fun setThemeMode(context: Context, mode: String): String {
        val normalized = when (mode.lowercase()) {
            MODE_SYNC, "mono", "nothing", "paytent" -> MODE_SYNC
            else -> MODE_HEALTH
        }
        prefs(context).edit().putString(KEY_THEME_MODE, normalized).apply()
        return normalized
    }

    fun updateDarkMode(context: Context, isDark: Boolean) {
        prefs(context).edit().putBoolean(KEY_IS_DARK, isDark).apply()
    }

    fun getDarkMode(context: Context): Boolean? {
        val p = prefs(context)
        return if (p.contains(KEY_IS_DARK)) p.getBoolean(KEY_IS_DARK, false) else null
    }

    fun updateAppTheme(context: Context, appTheme: String) {
        val normalized = appTheme.lowercase().takeIf {
            it == "mono" || it == "nothing" || it == "paytent"
        } ?: return
        prefs(context).edit().putString(KEY_APP_THEME, normalized).apply()
    }

    fun getAppTheme(context: Context): String {
        return prefs(context).getString(KEY_APP_THEME, "mono") ?: "mono"
    }
}
