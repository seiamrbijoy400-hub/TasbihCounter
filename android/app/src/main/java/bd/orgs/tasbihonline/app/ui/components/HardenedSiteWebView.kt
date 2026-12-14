package bd.orgs.tasbihonline.app.ui.components

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.ServiceWorkerClient
import android.webkit.ServiceWorkerController
import android.webkit.SslErrorHandler
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import bd.orgs.tasbihonline.app.security.NavigationPolicy
import bd.orgs.tasbihonline.app.security.UrlGuard
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Hardened WebView strictly pinned to https://tasbih-online.orgs.bd with:
 * - HTTPS-only exact host allowlist and ServiceWorker fetch filtering
 * - Disabled file/content access, geolocation, mixed content, and legacy JS interfaces
 * - Safe SSL error cancellation (never bypassed)
 * - SAF JSON backup export (blob URL handling) and import (onShowFileChooser)
 * - Offline cache fallback and graceful render-process recovery
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun HardenedSiteWebView(
    url: String,
    isOnline: Boolean,
    isDarkTheme: Boolean,
    reloadTrigger: Int = 0,
    onOpenExternalUrl: (String) -> Unit,
    onSecurityBlock: (String) -> Unit,
    onMainFrameError: () -> Unit,
    onRequestExportJson: (suggestedName: String, jsonPayload: String) -> Unit,
    onRootBackPressed: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var loadProgress by remember { mutableIntStateOf(0) }
    var canGoBack by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var pendingFileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }

    val fileChooserLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        pendingFileCallback?.onReceiveValue(if (uri != null) arrayOf(uri) else null)
        pendingFileCallback = null
    }

    BackHandler(enabled = canGoBack || onRootBackPressed != null) {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onRootBackPressed?.invoke()
        }
    }

    LaunchedEffect(webViewRef, isOnline) {
        val wv = webViewRef ?: return@LaunchedEffect
        val mode = if (isOnline) WebSettings.LOAD_DEFAULT else WebSettings.LOAD_CACHE_ELSE_NETWORK
        wv.settings.cacheMode = mode
        configureServiceWorkerHardening(mode)
    }

    LaunchedEffect(webViewRef, isDarkTheme) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
            WebSettingsCompat.setAlgorithmicDarkeningAllowed(wv.settings, isDarkTheme)
        }
    }

    LaunchedEffect(webViewRef, url) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (UrlGuard.evaluateWebViewNavigation(url) == NavigationPolicy.AllowInApp && wv.url != url) {
            wv.loadUrl(url)
        }
    }

    LaunchedEffect(reloadTrigger) {
        if (reloadTrigger > 0) {
            val wv = webViewRef ?: return@LaunchedEffect
            if (wv.url.isNullOrBlank()) {
                if (UrlGuard.evaluateWebViewNavigation(url) == NavigationPolicy.AllowInApp) {
                    wv.loadUrl(url)
                }
            } else {
                wv.reload()
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            pendingFileCallback?.onReceiveValue(null)
            pendingFileCallback = null
            webViewRef?.apply {
                stopLoading()
                webChromeClient = null
                destroy()
            }
            webViewRef = null
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                val cacheMode = if (isOnline) WebSettings.LOAD_DEFAULT else WebSettings.LOAD_CACHE_ELSE_NETWORK
                configureServiceWorkerHardening(cacheMode)

                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    // Remove legacy reflective JS bridges; never expose @JavascriptInterface
                    removeJavascriptInterface("searchBoxJavaBridge_")
                    removeJavascriptInterface("accessibility")
                    removeJavascriptInterface("accessibilityTraversal")

                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        @Suppress("DEPRECATION")
                        databaseEnabled = true
                        allowFileAccess = false
                        allowContentAccess = false
                        @Suppress("DEPRECATION")
                        allowFileAccessFromFileURLs = false
                        @Suppress("DEPRECATION")
                        allowUniversalAccessFromFileURLs = false
                        @Suppress("DEPRECATION")
                        saveFormData = false
                        @Suppress("DEPRECATION")
                        setGeolocationEnabled(false)
                        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        this.cacheMode = cacheMode
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            safeBrowsingEnabled = true
                        }
                    }

                    if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
                        WebSettingsCompat.setAlgorithmicDarkeningAllowed(settings, isDarkTheme)
                    }

                    setDownloadListener { downloadUrl, _, contentDisposition, mimeType, _ ->
                        val currentPage = this.url
                        val isAllowedOrigin = UrlGuard.evaluateWebViewNavigation(currentPage) == NavigationPolicy.AllowInApp
                        if (!isAllowedOrigin) return@setDownloadListener

                        if (downloadUrl.startsWith("blob:https://${UrlGuard.ALLOWED_HOST}/")) {
                            val quotedUrl = JSONObject.quote(downloadUrl)
                            val suggested = extractFilename(contentDisposition) ?: "tasbih-online-backup.json"
                            val readJs = """
                                (function() {
                                  try {
                                    var u = $quotedUrl;
                                    if (window.__tasbihBlobStore && window.__tasbihBlobStore[u]) {
                                      return window.__tasbihBlobStore[u];
                                    }
                                    return null;
                                  } catch (e) { return null; }
                                })();
                            """.trimIndent()
                            evaluateJavascript(readJs) { rawResult ->
                                val decoded = decodeJsString(rawResult)
                                if (!decoded.isNullOrBlank()) {
                                    onRequestExportJson(suggested, decoded)
                                }
                            }
                        } else if (UrlGuard.isSafeExternalUri(downloadUrl) &&
                            (mimeType?.contains("json") == true || downloadUrl.endsWith(".json"))
                        ) {
                            onOpenExternalUrl(downloadUrl)
                        }
                    }

                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            loadProgress = newProgress
                        }

                        override fun onShowFileChooser(
                            webView: WebView?,
                            filePathCallback: ValueCallback<Array<Uri>>?,
                            fileChooserParams: FileChooserParams?,
                        ): Boolean {
                            pendingFileCallback?.onReceiveValue(null)
                            pendingFileCallback = filePathCallback
                            fileChooserLauncher.launch(arrayOf("application/json", "text/plain"))
                            return true
                        }
                    }

                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, pageUrl: String?, favicon: Bitmap?) {
                            canGoBack = view?.canGoBack() == true
                        }

                        override fun onPageFinished(view: WebView?, pageUrl: String?) {
                            canGoBack = view?.canGoBack() == true
                            loadProgress = 100
                            if (UrlGuard.evaluateWebViewNavigation(pageUrl) == NavigationPolicy.AllowInApp) {
                                // Safely capture JSON Blob downloads before immediate URL.revokeObjectURL()
                                view?.evaluateJavascript(BLOB_CAPTURE_SHIM, null)
                            }
                        }

                        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                            val reqUrl = request?.url?.toString()
                            return when (val policy = UrlGuard.evaluateWebViewNavigation(reqUrl)) {
                                NavigationPolicy.AllowInApp -> false
                                is NavigationPolicy.OpenExternalBrowser -> {
                                    onOpenExternalUrl(policy.url)
                                    true
                                }
                                NavigationPolicy.Block -> {
                                    onSecurityBlock(reqUrl ?: "")
                                    true
                                }
                            }
                        }

                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest?,
                        ): WebResourceResponse? {
                            return filterSubresource(request)
                        }

                        override fun onReceivedSslError(
                            view: WebView?,
                            handler: SslErrorHandler?,
                            error: SslError?,
                        ) {
                            handler?.cancel()
                            onSecurityBlock("SSL certificate validation failed")
                            onMainFrameError()
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?,
                        ) {
                            if (request?.isForMainFrame == true) {
                                onMainFrameError()
                            }
                        }

                        override fun onRenderProcessGone(
                            view: WebView?,
                            detail: RenderProcessGoneDetail?,
                        ): Boolean {
                            onMainFrameError()
                            return true
                        }
                    }

                    if (UrlGuard.evaluateWebViewNavigation(url) == NavigationPolicy.AllowInApp) {
                        loadUrl(url)
                    }
                    webViewRef = this
                }
            },
        )

        if (loadProgress in 1..99) {
            LinearProgressIndicator(
                progress = { loadProgress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
            )
        }
    }
}

private val serviceWorkerConfigured = AtomicBoolean(false)

private fun configureServiceWorkerHardening(cacheMode: Int) {
    runCatching {
        val controller = ServiceWorkerController.getInstance()
        controller.serviceWorkerWebSettings.apply {
            allowContentAccess = false
            allowFileAccess = false
            blockNetworkLoads = false
            this.cacheMode = cacheMode
        }
        if (serviceWorkerConfigured.compareAndSet(false, true)) {
            controller.setServiceWorkerClient(object : ServiceWorkerClient() {
                override fun shouldInterceptRequest(request: WebResourceRequest?): WebResourceResponse? {
                    return filterSubresource(request)
                }
            })
        }
    }
}

private fun filterSubresource(request: WebResourceRequest?): WebResourceResponse? {
    val reqUrl = request?.url?.toString() ?: return null
    if (reqUrl.startsWith("data:") || reqUrl.startsWith("blob:")) {
        return null
    }
    return if (UrlGuard.isAllowedWebViewSubresource(reqUrl)) {
        null
    } else {
        WebResourceResponse(
            "text/plain",
            "utf-8",
            ByteArrayInputStream(ByteArray(0)),
        )
    }
}

private fun extractFilename(contentDisposition: String?): String? {
    if (contentDisposition.isNullOrBlank()) return null
    val match = Regex("filename=\"?([^\";]+)\"?").find(contentDisposition) ?: return null
    return match.groupValues[1].replace(Regex("[^a-zA-Z0-9._-]"), "").takeIf { it.isNotBlank() }
}

private fun decodeJsString(raw: String?): String? {
    if (raw.isNullOrBlank() || raw == "null") return null
    return runCatching {
        JSONObject("{\"v\":$raw}").optString("v", "").takeIf { it.isNotBlank() }
    }.getOrNull()
}

private val BLOB_CAPTURE_SHIM = """
    (function() {
      if (window.__tasbihBlobPatched) return;
      window.__tasbihBlobPatched = true;
      window.__tasbihBlobStore = Object.create(null);
      var origCreate = URL.createObjectURL;
      var origRevoke = URL.revokeObjectURL;
      URL.createObjectURL = function(obj) {
        var u = origCreate.call(URL, obj);
        try {
          if (obj && typeof obj.text === 'function' && (!obj.type || obj.type.indexOf('json') !== -1) && obj.size <= 2097152) {
            obj.text().then(function(txt) {
              window.__tasbihBlobStore[u] = txt;
            }).catch(function() {});
          }
        } catch (e) {}
        return u;
      };
      URL.revokeObjectURL = function(u) {
        setTimeout(function() {
          try { delete window.__tasbihBlobStore[u]; } catch (e) {}
          try { origRevoke.call(URL, u); } catch (e) {}
        }, 15000);
      };
    })();
""".trimIndent()
