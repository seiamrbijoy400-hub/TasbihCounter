package bd.orgs.tasbihonline.app.ui.screens.quran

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import bd.orgs.tasbihonline.app.BuildConfig
import bd.orgs.tasbihonline.app.domain.model.LanguageMode
import bd.orgs.tasbihonline.app.domain.model.OfflineAyah
import bd.orgs.tasbihonline.app.domain.model.SurahSummary
import bd.orgs.tasbihonline.app.ui.components.HardenedSiteWebView
import bd.orgs.tasbihonline.app.ui.i18n.AppStrings
import bd.orgs.tasbihonline.app.ui.state.TasbihUiState
import bd.orgs.tasbihonline.app.ui.theme.LocalSanctuaryColors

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
    onRequestExportJson: (suggestedName: String, jsonPayload: String) -> Unit,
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
            HardenedSiteWebView(
                url = targetUrl,
                isOnline = uiState.isOnline,
                isDarkTheme = isDarkTheme,
                onOpenExternalUrl = onOpenExternalUrl,
                onSecurityBlock = onSecurityBlock,
                onMainFrameError = {
                    webErrorFallback = true
                    tabMode = QuranTabMode.OFFLINE
                },
                onRequestExportJson = onRequestExportJson,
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
