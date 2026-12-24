package com.example

import android.content.Context
import java.security.MessageDigest

object FinbooEditionManager {
    const val EDITION_PUBLIC = "public"
    const val EDITION_ADMIN = "admin"

    private const val PREFS_NAME = "finboo_edition_prefs"
    private const val KEY_EDITION = "active_edition"
    private const val KEY_ADMIN_PIN_HASH = "admin_pin_sha256"

    fun getEdition(context: Context): String {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_EDITION, EDITION_PUBLIC)
        return if (raw == EDITION_ADMIN) EDITION_ADMIN else EDITION_PUBLIC
    }

    fun setEdition(context: Context, edition: String): String {
        val normalized = if (edition == EDITION_ADMIN) EDITION_ADMIN else EDITION_PUBLIC
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_EDITION, normalized).apply()
        return normalized
    }

    fun hasAdminPin(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return !prefs.getString(KEY_ADMIN_PIN_HASH, null).isNullOrBlank()
    }

    fun setAdminPin(context: Context, pin: String?) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val trimmed = pin?.trim().orEmpty()
        if (trimmed.isEmpty()) {
            prefs.edit().remove(KEY_ADMIN_PIN_HASH).apply()
        } else {
            prefs.edit().putString(KEY_ADMIN_PIN_HASH, sha256(trimmed)).apply()
        }
    }

    fun verifyAdminPin(context: Context, pin: String?): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedHash = prefs.getString(KEY_ADMIN_PIN_HASH, null)
        if (savedHash.isNullOrBlank()) return true
        val candidate = pin?.trim().orEmpty()
        if (candidate.isEmpty()) return false
        return sha256(candidate) == savedHash
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
