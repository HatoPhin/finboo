package com.example

import android.util.Base64
import android.webkit.JavascriptInterface

data class PendingFileExport(
    val bytes: ByteArray,
    val mimeType: String,
    val fileName: String
)

class FinbooJsBridge(
    private val onThemeUpdate: (Boolean) -> Unit,
    private val onRequestFileExport: (PendingFileExport) -> Unit,
    private val onOpenOAuthUrl: (String) -> Unit,
    private val onGetNotificationPermission: () -> String,
    private val onRequestNotificationPermission: () -> Unit,
    private val onShowNativeNotification: (title: String, body: String, tag: String?, cardSettingId: String?) -> Boolean,
    private val onSyncNotificationSchedule: (eventsJson: String, enabled: Boolean, sentKeysJson: String?) -> Unit,
    private val onGetScheduledNotificationCount: () -> Int,
    private val onGetEdition: () -> String,
    private val onSetEdition: (String) -> String,
    private val onHasAdminPin: () -> Boolean,
    private val onVerifyAdminPin: (String?) -> Boolean,
    private val onSetAdminPin: (String?) -> Unit,
    private val onUpdateWidgetData: (String) -> Unit,
    private val onGetWidgetThemeMode: () -> String,
    private val onSetWidgetThemeMode: (String) -> String,
    private val onRequestPinWidget: () -> Boolean
) {
    @JavascriptInterface
    fun onThemeChanged(isDark: Boolean) {
        onThemeUpdate(isDark)
    }

    @JavascriptInterface
    fun openOAuthUrl(url: String?) {
        val target = url?.trim().orEmpty()
        if (target.startsWith("https://") || target.startsWith("http://")) {
            onOpenOAuthUrl(target)
        }
    }

    @JavascriptInterface
    fun getNotificationPermission(): String {
        return onGetNotificationPermission()
    }

    @JavascriptInterface
    fun requestNotificationPermission() {
        onRequestNotificationPermission()
    }

    @JavascriptInterface
    fun showNativeNotification(
        title: String?,
        body: String?,
        tag: String?,
        cardSettingId: String?
    ): Boolean {
        return onShowNativeNotification(title.orEmpty(), body.orEmpty(), tag, cardSettingId)
    }

    @JavascriptInterface
    fun syncNotificationSchedule(eventsJson: String?, enabled: Boolean, sentKeysJson: String?) {
        onSyncNotificationSchedule(eventsJson ?: "[]", enabled, sentKeysJson)
    }

    @JavascriptInterface
    fun getScheduledNotificationCount(): Int {
        return onGetScheduledNotificationCount()
    }

    @JavascriptInterface
    fun getEdition(): String {
        return onGetEdition()
    }

    @JavascriptInterface
    fun setEdition(edition: String?): String {
        return onSetEdition(edition ?: FinbooEditionManager.EDITION_PUBLIC)
    }

    @JavascriptInterface
    fun hasAdminPin(): Boolean {
        return onHasAdminPin()
    }

    @JavascriptInterface
    fun verifyAdminPin(pin: String?): Boolean {
        return onVerifyAdminPin(pin)
    }

    @JavascriptInterface
    fun setAdminPin(pin: String?) {
        onSetAdminPin(pin)
    }

    @JavascriptInterface
    fun updateWidgetData(snapshotJson: String?) {
        if (!snapshotJson.isNullOrBlank()) {
            onUpdateWidgetData(snapshotJson)
        }
    }

    @JavascriptInterface
    fun getWidgetThemeMode(): String {
        return onGetWidgetThemeMode()
    }

    @JavascriptInterface
    fun setWidgetThemeMode(mode: String?): String {
        return onSetWidgetThemeMode(mode ?: FinbooWidgetStore.MODE_HEALTH)
    }

    @JavascriptInterface
    fun requestPinWidget(): Boolean {
        return onRequestPinWidget()
    }

    @JavascriptInterface
    fun saveBase64File(base64Payload: String, mimeType: String?, fileName: String?) {
        val cleaned = base64Payload.substringAfter("base64,", base64Payload).trim()
        if (cleaned.isEmpty()) return

        val decodedBytes = try {
            Base64.decode(cleaned, Base64.DEFAULT)
        } catch (_: IllegalArgumentException) {
            return
        }

        val resolvedName = fileName?.takeIf { it.isNotBlank() } ?: "finboo_export.bin"
        val resolvedMime = mimeType?.takeIf { it.isNotBlank() } ?: inferMimeType(resolvedName)
        onRequestFileExport(
            PendingFileExport(
                bytes = decodedBytes,
                mimeType = resolvedMime,
                fileName = resolvedName
            )
        )
    }

    private fun inferMimeType(fileName: String): String {
        val lower = fileName.lowercase()
        return when {
            lower.endsWith(".pdf") -> "application/pdf"
            lower.endsWith(".json") -> "application/json"
            lower.endsWith(".csv") -> "text/csv"
            lower.endsWith(".png") -> "image/png"
            lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
            else -> "application/octet-stream"
        }
    }
}
