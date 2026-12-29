package com.example

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.browser.customtabs.CustomTabsIntent
import androidx.webkit.WebViewAssetLoader
import org.json.JSONObject

object FinbooWebViewConfig {
    const val APP_HOST = "appassets.androidplatform.net"
    const val START_URL = "https://$APP_HOST/assets/index.html"
    const val OAUTH_REDIRECT_URI = FinbooBridgeScripts.OAUTH_REDIRECT_URI
    const val JS_BRIDGE_NAME = "AndroidBridge"

    @SuppressLint("SetJavaScriptEnabled")
    fun configure(
        webView: WebView,
        context: Context,
        bridge: FinbooJsBridge,
        onProgressChanged: (Int) -> Unit,
        onPageLoaded: () -> Unit,
        onShowFileChooser: (
            filePathCallback: ValueCallback<Array<Uri>>,
            acceptTypes: Array<String>,
            allowMultiple: Boolean
        ) -> Boolean,
        onOpenExternalUrlFailed: () -> Unit
    ) {
        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
            .build()

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowContentAccess = true
            allowFileAccess = false
            loadsImagesAutomatically = true
            useWideViewPort = true
            loadWithOverviewMode = true
            builtInZoomControls = false
            displayZoomControls = false
            setSupportZoom(false)
            mediaPlaybackRequiresUserGesture = false
            cacheMode = WebSettings.LOAD_DEFAULT
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            textZoom = 100
        }

        CookieManager.getInstance().apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(webView, true)
        }

        webView.overScrollMode = WebView.OVER_SCROLL_NEVER
        webView.addJavascriptInterface(bridge, JS_BRIDGE_NAME)

        webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView,
                request: WebResourceRequest
            ): WebResourceResponse? {
                return assetLoader.shouldInterceptRequest(request.url)
            }

            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                val uri = request.url ?: return false
                val host = uri.host?.lowercase()
                if (host == APP_HOST) {
                    return false
                }

                val scheme = uri.scheme?.lowercase()
                if (scheme == "http" || scheme == "https") {
                    openInCustomTabOrBrowser(context, uri, onOpenExternalUrlFailed)
                    return true
                }

                if (scheme == "mailto" || scheme == "tel") {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    } catch (_: Exception) {
                        onOpenExternalUrlFailed()
                    }
                    return true
                }

                return false
            }

            override fun onPageFinished(view: WebView, url: String?) {
                super.onPageFinished(view, url)
                view.evaluateJavascript(FinbooBridgeScripts.ANDROID_BRIDGE_SCRIPT, null)
                view.evaluateJavascript(FinbooSettingsScript.SETTINGS_HUB_SCRIPT, null)
                onPageLoaded()
            }

            override fun onRenderProcessGone(
                view: WebView,
                detail: android.webkit.RenderProcessGoneDetail
            ): Boolean {
                view.reload()
                return true
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                super.onProgressChanged(view, newProgress)
                onProgressChanged(newProgress)
            }

            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                if (filePathCallback == null) return false
                val acceptTypes = fileChooserParams?.acceptTypes ?: arrayOf("*/*")
                val allowMultiple =
                    fileChooserParams?.mode == FileChooserParams.MODE_OPEN_MULTIPLE
                return onShowFileChooser(filePathCallback, acceptTypes, allowMultiple)
            }
        }
    }

    fun dispatchAuthCallback(webView: WebView, callbackUrl: String) {
        val quoted = JSONObject.quote(callbackUrl)
        webView.evaluateJavascript(
            "if(typeof window.__finbooHandleAuthCallback==='function'){window.__finbooHandleAuthCallback($quoted);}",
            null
        )
    }

    fun dispatchNotificationPermissionResult(webView: WebView, status: String) {
        val quoted = JSONObject.quote(status)
        webView.evaluateJavascript(
            "if(typeof window.__finbooOnNotificationPermissionResult==='function'){window.__finbooOnNotificationPermissionResult($quoted);}",
            null
        )
    }

    fun dispatchOpenCardDetail(webView: WebView, cardSettingId: String) {
        val quoted = JSONObject.quote(cardSettingId)
        webView.evaluateJavascript(
            "if(typeof window.__finbooOpenCardDetail==='function'){window.__finbooOpenCardDetail($quoted);}",
            null
        )
    }

    fun dispatchEditionChanged(webView: WebView, edition: String) {
        val quoted = JSONObject.quote(edition)
        webView.evaluateJavascript(
            "if(typeof window.__finbooOnEditionChanged==='function'){window.__finbooOnEditionChanged($quoted);}",
            null
        )
    }

    fun dispatchSwitchTab(webView: WebView, tab: String) {
        val quoted = JSONObject.quote(tab)
        webView.evaluateJavascript(
            "if(typeof window.switchTab==='function'){window.switchTab($quoted);}",
            null
        )
    }

    fun openInCustomTabOrBrowser(
        context: Context,
        uri: Uri,
        onFailed: () -> Unit
    ) {
        try {
            val customTabsIntent = CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()
            customTabsIntent.launchUrl(context, uri)
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
            } catch (_: Exception) {
                onFailed()
            }
        }
    }

    fun handleBackNavigation(webView: WebView, onExitApp: () -> Unit) {
        val backScript = """
            (function() {
              try {
                var overlays = Array.prototype.slice.call(document.querySelectorAll('[id$="-overlay"]'));
                var visible = overlays.filter(function(el) {
                  var cs = window.getComputedStyle(el);
                  return cs && cs.display !== 'none' && cs.visibility !== 'hidden' && parseFloat(cs.opacity || '1') > 0;
                });
                if (visible.length > 0) {
                  visible.sort(function(a, b) {
                    return (parseInt(window.getComputedStyle(b).zIndex || '0', 10) || 0) -
                           (parseInt(window.getComputedStyle(a).zIndex || '0', 10) || 0);
                  });
                  var top = visible[0];
                  if (typeof window.hideModal === 'function') {
                    window.hideModal(top.id);
                  } else {
                    top.style.display = 'none';
                  }
                  return 'modal';
                }
                if (typeof window.__finbooSettingsBack === 'function' && window.__finbooSettingsBack() === 'subpage') {
                  return 'settings_subpage';
                }
                if (typeof window.switchTab === 'function' && window.switchTab._cur && window.switchTab._cur !== 'dashboard') {
                  window.switchTab('dashboard');
                  return 'tab';
                }
              } catch (_) {}
              return 'none';
            })();
        """.trimIndent()

        webView.evaluateJavascript(backScript) { result ->
            val cleaned = result?.trim('"') ?: "none"
            if (cleaned == "none") {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    onExitApp()
                }
            }
        }
    }

    fun mapAcceptTypesToMimeTypes(acceptTypes: Array<String>): Array<String> {
        val mapped = LinkedHashSet<String>()
        for (raw in acceptTypes) {
            for (token in raw.split(",")) {
                val entry = token.trim().lowercase()
                if (entry.isEmpty()) continue
                when {
                    entry.contains("/") -> mapped.add(entry)
                    entry == ".csv" -> {
                        mapped.add("text/csv")
                        mapped.add("text/comma-separated-values")
                        mapped.add("text/plain")
                    }
                    entry == ".tsv" -> {
                        mapped.add("text/tab-separated-values")
                        mapped.add("text/plain")
                    }
                    entry == ".txt" -> mapped.add("text/plain")
                    entry == ".pdf" -> mapped.add("application/pdf")
                    entry == ".json" -> {
                        mapped.add("application/json")
                        mapped.add("text/plain")
                    }
                    entry == ".png" -> mapped.add("image/png")
                    entry == ".jpg" || entry == ".jpeg" -> mapped.add("image/jpeg")
                    entry == ".webp" -> mapped.add("image/webp")
                    else -> mapped.add("*/*")
                }
            }
        }
        if (mapped.isEmpty() || mapped.contains("*/*")) {
            return arrayOf("*/*")
        }
        return mapped.toTypedArray()
    }
}
