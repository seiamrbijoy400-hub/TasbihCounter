package bd.orgs.tasbihonline.app.ui.screens.quran

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.http.SslError
import android.os.Build
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import bd.orgs.tasbihonline.app.BuildConfig
import bd.orgs.tasbihonline.app.domain.model.LanguageMode
import bd.orgs.tasbihonline.app.domain.model.OfflineAyah
import bd.orgs.tasbihonline.app.domain.model.SurahSummary
import bd.orgs.tasbihonline.app.security.NavigationPolicy
import bd.orgs.tasbihonline.app.security.UrlGuard
import bd.orgs.tasbihonline.app.ui.i18n.AppStrings
import bd.orgs.tasbihonline.app.ui.state.TasbihUiState
import bd.orgs.tasbihonline.app.ui.theme.LocalSanctuaryColors
import java.io.ByteArrayInputStream

private enum class QuranTabMode {
    LIVE, OFFLINE
}

@Composable
fun QuranScreen(
    uiState: TasbihUiState,
    strings: AppStrings,
    isDarkTheme: Boolean,
    onOpenExternalUrl: (String) -> Unit,
    onSecurityBlock: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = uiState.preferences.lang
    val baseQuranPath = if (lang == LanguageMode.BN) "/bn/quran" else "/quran"
    val defaultUrl = "${BuildConfig.SITE_BASE_URL}$baseQuranPath"

    var tabMode by rememberSaveable {
        mutableStateOf(if (uiState.isOnline) QuranTabMode.LIVE else QuranTabMode.OFFLINE)
    }
    var targetUrl by rememberSaveable { mutableStateOf(defaultUrl) }
    var webErrorFallback by rememberSaveable { mutableStateOf(false) }
    var selectedOfflineSurah by remember { mutableStateOf<SurahSummary?>(null) }

    LaunchedEffect(lang) {
        val currentSlug = targetUrl.substringAfter("/quran/", missingDelimiterValue = "")
        targetUrl = if (currentSlug.isNotBlank() && !currentSlug.contains("?")) {
            "${BuildConfig.SITE_BASE_URL}$baseQuranPath/$currentSlug"
        } else {
            defaultUrl
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Mode Switcher Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = tabMode == QuranTabMode.LIVE,
                        onClick = {
                            webErrorFallback = false
                            tabMode = QuranTabMode.LIVE
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        icon = {
                            Icon(
                                Icons.Rounded.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                    ) {
                        Text(strings.quranLiveTab)
                    }
                    SegmentedButton(
                        selected = tabMode == QuranTabMode.OFFLINE,
                        onClick = { tabMode = QuranTabMode.OFFLINE },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        icon = {
                            Icon(
                                Icons.Rounded.MenuBook,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                    ) {
                        Text(strings.quranOfflineTab)
                    }
                }

                if (!uiState.isOnline || webErrorFallback) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WifiOff,
                                contentDescription = null,
                                tint = LocalSanctuaryColors.current.gold,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = strings.offlineModeBanner,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        TextButton(
                            onClick = {
                                webErrorFallback = false
                                tabMode = QuranTabMode.LIVE
                            },
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.retryConnection)
                        }
                    }
                }
            }
        }

        if (tabMode == QuranTabMode.LIVE && !webErrorFallback) {
            SecureQuranWebView(
                url = targetUrl,
                isOnline = uiState.isOnline,
                isDarkTheme = isDarkTheme,
                onOpenExternalUrl = onOpenExternalUrl,
                onSecurityBlock = onSecurityBlock,
                onFallbackToOffline = {
                    webErrorFallback = true
                    tabMode = QuranTabMode.OFFLINE
                },
                modifier = Modifier.weight(1f),
            )
        } else {
            OfflineQuranExplorer(
                uiState = uiState,
                strings = strings,
                selectedSurah = selectedOfflineSurah,
                onSelectSurah = { surah ->
                    val hasEssential = uiState.offlineQuran?.essentialSurahs?.containsKey(surah.slug) == true
                    if (hasEssential || !uiState.isOnline) {
                        selectedOfflineSurah = surah
                    } else {
                        targetUrl = "${BuildConfig.SITE_BASE_URL}$baseQuranPath/${surah.slug}"
                        webErrorFallback = false
                        tabMode = QuranTabMode.LIVE
                    }
                },
                onOpenSurahInLiveReader = { surah ->
                    targetUrl = "${BuildConfig.SITE_BASE_URL}$baseQuranPath/${surah.slug}"
                    webErrorFallback = false
                    tabMode = QuranTabMode.LIVE
                },
                onCloseSurah = { selectedOfflineSurah = null },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SecureQuranWebView(
    url: String,
    isOnline: Boolean,
    isDarkTheme: Boolean,
    onOpenExternalUrl: (String) -> Unit,
    onSecurityBlock: (String) -> Unit,
    onFallbackToOffline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var loadProgress by remember { mutableIntStateOf(0) }
    var canGoBack by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    BackHandler(enabled = canGoBack) {
        webViewRef?.goBack()
    }

    LaunchedEffect(webViewRef, isOnline) {
        webViewRef?.settings?.cacheMode = if (isOnline) {
            WebSettings.LOAD_DEFAULT
        } else {
            WebSettings.LOAD_CACHE_ELSE_NETWORK
        }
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

    DisposableEffect(Unit) {
        onDispose {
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
                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    // Harden WebView surface against file/content access, JS bridges, and cleartext leaks
                    removeJavascriptInterface("searchBoxJavaBridge_")
                    removeJavascriptInterface("accessibility")
                    removeJavascriptInterface("accessibilityTraversal")

                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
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
                        cacheMode = if (isOnline) WebSettings.LOAD_DEFAULT else WebSettings.LOAD_CACHE_ELSE_NETWORK
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            safeBrowsingEnabled = true
                        }
                    }

                    if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
                        WebSettingsCompat.setAlgorithmicDarkeningAllowed(settings, isDarkTheme)
                    }

                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            loadProgress = newProgress
                        }
                    }

                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, pageUrl: String?, favicon: Bitmap?) {
                            canGoBack = view?.canGoBack() == true
                        }

                        override fun onPageFinished(view: WebView?, pageUrl: String?) {
                            canGoBack = view?.canGoBack() == true
                            loadProgress = 100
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

                        override fun onReceivedSslError(
                            view: WebView?,
                            handler: SslErrorHandler?,
                            error: SslError?,
                        ) {
                            // Never bypass TLS certificate validation
                            handler?.cancel()
                            onSecurityBlock("SSL certificate validation failed")
                            onFallbackToOffline()
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?,
                        ) {
                            if (request?.isForMainFrame == true) {
                                onFallbackToOffline()
                            }
                        }

                        override fun onRenderProcessGone(
                            view: WebView?,
                            detail: RenderProcessGoneDetail?,
                        ): Boolean {
                            onFallbackToOffline()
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

@Composable
private fun OfflineQuranExplorer(
    uiState: TasbihUiState,
    strings: AppStrings,
    selectedSurah: SurahSummary?,
    onSelectSurah: (SurahSummary) -> Unit,
    onOpenSurahInLiveReader: (SurahSummary) -> Unit,
    onCloseSurah: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bundle = uiState.offlineQuran
    val lang = uiState.preferences.lang

    if (selectedSurah != null && bundle != null) {
        val verses = bundle.essentialSurahs[selectedSurah.slug].orEmpty()
        OfflineSurahReader(
            surah = selectedSurah,
            verses = verses,
            lang = lang,
            isOnline = uiState.isOnline,
            strings = strings,
            onBack = onCloseSurah,
            onOpenLive = { onOpenSurahInLiveReader(selectedSurah) },
            modifier = modifier,
        )
        return
    }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    val surahs = remember(bundle, searchQuery) {
        val q = searchQuery.trim().lowercase()
        val all = bundle?.surahs.orEmpty()
        if (q.isEmpty()) {
            all
        } else {
            all.filter { s ->
                s.id.toString() == q ||
                    s.transliteration.lowercase().contains(q) ||
                    s.translation.lowercase().contains(q) ||
                    s.arabicName.contains(q)
            }
        }
    }

    val essentialSlugs = bundle?.essentialSurahs?.keys.orEmpty()

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(16.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = strings.essentialOfflineNotice,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchSurahHint) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.cancel)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        items(surahs, key = { it.id }) { surah ->
            val hasOfflineText = surah.slug in essentialSlugs
            SurahRowCard(
                surah = surah,
                hasOfflineText = hasOfflineText,
                strings = strings,
                onClick = { onSelectSurah(surah) },
            )
        }
    }
}

@Composable
private fun SurahRowCard(
    surah: SurahSummary,
    hasOfflineText: Boolean,
    strings: AppStrings,
    onClick: () -> Unit,
) {
    val goldColor = LocalSanctuaryColors.current.gold
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (hasOfflineText) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
            },
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = surah.id.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = surah.transliteration, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${surah.translation} · ${surah.totalVerses} ${strings.versesLabel}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = surah.arabicName,
                    style = MaterialTheme.typography.titleLarge,
                    color = goldColor,
                )
                if (hasOfflineText) {
                    Text(
                        text = "Offline",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun OfflineSurahReader(
    surah: SurahSummary,
    verses: List<OfflineAyah>,
    lang: LanguageMode,
    isOnline: Boolean,
    strings: AppStrings,
    onBack: () -> Unit,
    onOpenLive: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(16.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(surah.transliteration)
                }
                if (isOnline) {
                    Button(onClick = onOpenLive) {
                        Text(strings.quranLiveTab)
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                ) {
                    Text(text = surah.arabicName, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "${surah.transliteration} — ${surah.translation}",
                        style = MaterialTheme.typography.titleMedium,
                        color = LocalSanctuaryColors.current.gold,
                    )
                    Text(
                        text = "${surah.totalVerses} ${strings.versesLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (verses.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text(text = strings.essentialOfflineNotice, style = MaterialTheme.typography.bodyMedium)
                        Button(onClick = onOpenLive) {
                            Text(strings.quranLiveTab)
                        }
                    }
                }
            }
        } else {
            items(verses, key = { it.verse }) { ayah ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text(
                            text = "${surah.id}:${ayah.verse}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = ayah.arabic,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 26.sp,
                                lineHeight = 40.sp,
                            ),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            text = if (lang == LanguageMode.BN) ayah.bn else ayah.en,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
