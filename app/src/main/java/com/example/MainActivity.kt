package com.example

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.ValueCallback
import android.webkit.WebView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.FinbooSplashOverlay
import com.example.ui.theme.FinbooDarkBackground
import com.example.ui.theme.FinbooLightBackground
import com.example.ui.theme.FinbooTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {

    private var webViewRef: WebView? = null
    private var pendingFileCallback: ValueCallback<Array<Uri>>? = null
    private var pendingExport: PendingFileExport? = null
    private var pendingAuthCallbackUrl: String? = null
    private var pendingCardSettingId: String? = null
    private var pendingWidgetTab: String? = null

    private val isDarkThemeFlow = MutableStateFlow<Boolean?>(null)
    private val isPageLoadedFlow = MutableStateFlow(false)
    private val loadProgressFlow = MutableStateFlow(0.15f)
    private val editionFlow = MutableStateFlow(FinbooEditionManager.EDITION_PUBLIC)

    private val openSingleFileLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            val callback = pendingFileCallback
            pendingFileCallback = null
            callback?.onReceiveValue(if (uri != null) arrayOf(uri) else null)
        }

    private val openMultipleFilesLauncher =
        registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
            val callback = pendingFileCallback
            pendingFileCallback = null
            callback?.onReceiveValue(if (uris.isNotEmpty()) uris.toTypedArray() else null)
        }

    private val createDocumentLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
            val exportData = pendingExport
            pendingExport = null
            if (uri == null || exportData == null) return@registerForActivityResult

            try {
                contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(exportData.bytes)
                    stream.flush()
                }
                Toast.makeText(this, getString(R.string.save_file_success), Toast.LENGTH_SHORT)
                    .show()
            } catch (_: Exception) {
                Toast.makeText(this, getString(R.string.save_file_error), Toast.LENGTH_SHORT)
                    .show()
            }
        }

    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val status = if (granted) "granted" else "denied"
            webViewRef?.let { webView ->
                FinbooWebViewConfig.dispatchNotificationPermissionResult(webView, status)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        FinbooNotificationManager.ensureChannel(this)

        // Restore last known Finboo theme so the splash screen matches immediately
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.contains(KEY_DARK_THEME)) {
            isDarkThemeFlow.value = prefs.getBoolean(KEY_DARK_THEME, false)
        }
        editionFlow.value = FinbooEditionManager.getEdition(this)

        if (FinbooNotificationStore.isEnabled(this)) {
            FinbooNotificationScheduler.scheduleDailyChecks(this)
        }

        captureIntentExtras(intent)

        val jsBridge = FinbooJsBridge(
            onThemeUpdate = { isDark ->
                runOnUiThread {
                    isDarkThemeFlow.value = isDark
                    prefs.edit().putBoolean(KEY_DARK_THEME, isDark).apply()
                    FinbooWidgetStore.updateDarkMode(this, isDark)
                    FinbooWidgetProvider.updateAll(this)
                    webViewRef?.setBackgroundColor(
                        if (isDark) AndroidColor.parseColor("#0A0F0C")
                        else AndroidColor.parseColor("#F2F4F3")
                    )
                }
            },
            onRequestFileExport = { export ->
                runOnUiThread {
                    pendingExport = export
                    createDocumentLauncher.launch(export.fileName)
                }
            },
            onOpenOAuthUrl = { url ->
                runOnUiThread {
                    FinbooWebViewConfig.openInCustomTabOrBrowser(
                        context = this,
                        uri = Uri.parse(url),
                        onFailed = {
                            Toast.makeText(
                                this,
                                getString(R.string.oauth_open_error),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }
            },
            onGetNotificationPermission = {
                FinbooNotificationManager.getPermissionStatus(this)
            },
            onRequestNotificationPermission = {
                runOnUiThread {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val current = FinbooNotificationManager.getPermissionStatus(this)
                        if (current == "granted") {
                            webViewRef?.let {
                                FinbooWebViewConfig.dispatchNotificationPermissionResult(
                                    it,
                                    "granted"
                                )
                            }
                        } else {
                            requestNotificationPermissionLauncher.launch(
                                Manifest.permission.POST_NOTIFICATIONS
                            )
                        }
                    } else {
                        val status = FinbooNotificationManager.getPermissionStatus(this)
                        webViewRef?.let {
                            FinbooWebViewConfig.dispatchNotificationPermissionResult(it, status)
                        }
                    }
                }
            },
            onShowNativeNotification = { title, body, tag, cardSettingId ->
                FinbooNotificationManager.showNotification(
                    context = this,
                    title = title,
                    body = body,
                    tag = tag,
                    cardSettingId = cardSettingId
                )
            },
            onSyncNotificationSchedule = { eventsJson, enabled, sentKeysJson ->
                FinbooNotificationStore.syncSchedule(this, eventsJson, enabled, sentKeysJson)
                if (enabled) {
                    FinbooNotificationScheduler.scheduleDailyChecks(this)
                } else {
                    FinbooNotificationScheduler.cancelAll(this)
                }
            },
            onGetScheduledNotificationCount = {
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                FinbooNotificationStore.getScheduledCountForFuture(this, today)
            },
            onGetEdition = {
                FinbooEditionManager.getEdition(this)
            },
            onSetEdition = { edition ->
                val normalized = FinbooEditionManager.setEdition(this, edition)
                runOnUiThread {
                    editionFlow.value = normalized
                    webViewRef?.let { FinbooWebViewConfig.dispatchEditionChanged(it, normalized) }
                }
                normalized
            },
            onHasAdminPin = {
                FinbooEditionManager.hasAdminPin(this)
            },
            onVerifyAdminPin = { pin ->
                FinbooEditionManager.verifyAdminPin(this, pin)
            },
            onSetAdminPin = { pin ->
                FinbooEditionManager.setAdminPin(this, pin)
            },
            onUpdateWidgetData = { json ->
                if (FinbooWidgetStore.saveSnapshotJson(this, json) != null) {
                    FinbooWidgetProvider.updateAll(this)
                }
            },
            onGetWidgetThemeMode = {
                FinbooWidgetStore.getThemeMode(this)
            },
            onSetWidgetThemeMode = { mode ->
                val saved = FinbooWidgetStore.setThemeMode(this, mode)
                FinbooWidgetProvider.updateAll(this)
                saved
            },
            onRequestPinWidget = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val manager = AppWidgetManager.getInstance(this)
                    val provider = ComponentName(this, FinbooWidgetProvider::class.java)
                    if (manager.isRequestPinAppWidgetSupported) {
                        manager.requestPinAppWidget(provider, null, null)
                    } else {
                        false
                    }
                } else {
                    false
                }
            }
        )

        setContent {
            val systemDark = isSystemInDarkTheme()
            val detectedDark by isDarkThemeFlow.collectAsStateWithLifecycle()
            val isDark = detectedDark ?: systemDark
            val isPageLoaded by isPageLoadedFlow.collectAsStateWithLifecycle()
            val loadProgress by loadProgressFlow.collectAsStateWithLifecycle()
            val edition by editionFlow.collectAsStateWithLifecycle()

            LaunchedEffect(isDark) {
                val style = if (isDark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            FinbooTheme(darkTheme = isDark) {
                FinbooHostScreen(
                    isDark = isDark,
                    isPageLoaded = isPageLoaded,
                    loadProgress = loadProgress,
                    edition = edition,
                    onCreateWebView = { webView ->
                        webViewRef = webView
                        FinbooWebViewConfig.configure(
                            webView = webView,
                            context = this,
                            bridge = jsBridge,
                            onProgressChanged = { progress ->
                                runOnUiThread {
                                    loadProgressFlow.value = (progress / 100f).coerceIn(0.15f, 1f)
                                }
                            },
                            onPageLoaded = {
                                runOnUiThread {
                                    loadProgressFlow.value = 1f
                                    isPageLoadedFlow.value = true
                                    flushPendingIntents()
                                }
                            },
                            onShowFileChooser = { callback, acceptTypes, allowMultiple ->
                                pendingFileCallback?.onReceiveValue(null)
                                pendingFileCallback = callback
                                val mimeTypes =
                                    FinbooWebViewConfig.mapAcceptTypesToMimeTypes(acceptTypes)
                                try {
                                    if (allowMultiple) {
                                        openMultipleFilesLauncher.launch(mimeTypes)
                                    } else {
                                        openSingleFileLauncher.launch(mimeTypes)
                                    }
                                    true
                                } catch (_: Exception) {
                                    pendingFileCallback?.onReceiveValue(null)
                                    pendingFileCallback = null
                                    false
                                }
                            },
                            onOpenExternalUrlFailed = {
                                runOnUiThread {
                                    Toast.makeText(
                                        this,
                                        getString(R.string.open_link_error),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        )
                        webView.loadUrl(FinbooWebViewConfig.START_URL)
                    },
                    onBackPressed = {
                        val currentWebView = webViewRef
                        if (currentWebView != null) {
                            FinbooWebViewConfig.handleBackNavigation(
                                webView = currentWebView,
                                onExitApp = { finish() }
                            )
                        } else {
                            finish()
                        }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        captureIntentExtras(intent)
        if (isPageLoadedFlow.value) {
            flushPendingIntents()
        }
    }

    private fun captureIntentExtras(intent: Intent?) {
        if (intent == null) return
        val data = intent.data
        if (data != null && data.scheme == "finboo" && data.host == "auth-callback") {
            pendingAuthCallbackUrl = data.toString()
        }
        val csId = intent.getStringExtra(FinbooNotificationManager.EXTRA_CARD_SETTING_ID)
        if (!csId.isNullOrBlank()) {
            pendingCardSettingId = csId
        }
        val widgetTab = intent.getStringExtra(FinbooWidgetProvider.EXTRA_WIDGET_TAB)
        if (!widgetTab.isNullOrBlank()) {
            pendingWidgetTab = widgetTab
        }
    }

    private fun flushPendingIntents() {
        val webView = webViewRef ?: return
        pendingAuthCallbackUrl?.let { authUrl ->
            pendingAuthCallbackUrl = null
            FinbooWebViewConfig.dispatchAuthCallback(webView, authUrl)
        }
        pendingCardSettingId?.let { csId ->
            pendingCardSettingId = null
            FinbooWebViewConfig.dispatchOpenCardDetail(webView, csId)
        }
        pendingWidgetTab?.let { tab ->
            pendingWidgetTab = null
            FinbooWebViewConfig.dispatchSwitchTab(webView, tab)
        }
    }

    override fun onDestroy() {
        pendingFileCallback?.onReceiveValue(null)
        pendingFileCallback = null
        webViewRef?.apply {
            stopLoading()
            removeJavascriptInterface(FinbooWebViewConfig.JS_BRIDGE_NAME)
            destroy()
        }
        webViewRef = null
        super.onDestroy()
    }

    companion object {
        private const val PREFS_NAME = "finboo_native_prefs"
        private const val KEY_DARK_THEME = "last_dark_theme"
    }
}

@Composable
private fun FinbooHostScreen(
    isDark: Boolean,
    isPageLoaded: Boolean,
    loadProgress: Float,
    edition: String,
    onCreateWebView: (WebView) -> Unit,
    onBackPressed: () -> Unit
) {
    val containerBg = if (isDark) FinbooDarkBackground else FinbooLightBackground
    var initialized by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        onBackPressed()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = containerBg,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("finboo_webview"),
                factory = { context ->
                    WebView(context).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(
                            if (isDark) AndroidColor.parseColor("#0A0F0C")
                            else AndroidColor.parseColor("#F2F4F3")
                        )
                        if (!initialized) {
                            initialized = true
                            onCreateWebView(this)
                        }
                    }
                }
            )

            FinbooSplashOverlay(
                visible = !isPageLoaded,
                loadProgress = loadProgress,
                isDark = isDark,
                edition = edition
            )
        }
    }
}
