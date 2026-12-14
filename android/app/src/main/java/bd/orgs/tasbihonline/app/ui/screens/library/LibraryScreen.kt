package bd.orgs.tasbihonline.app.ui.screens.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bd.orgs.tasbihonline.app.domain.counter.CounterReducer
import bd.orgs.tasbihonline.app.domain.model.DhikrCategory
import bd.orgs.tasbihonline.app.domain.model.DhikrItem
import bd.orgs.tasbihonline.app.domain.model.LanguageMode
import bd.orgs.tasbihonline.app.security.UrlGuard
import bd.orgs.tasbihonline.app.ui.components.ConfirmationDialog
import bd.orgs.tasbihonline.app.ui.i18n.AppStrings
import bd.orgs.tasbihonline.app.ui.state.TasbihUiState
import bd.orgs.tasbihonline.app.ui.theme.LocalSanctuaryColors

private enum class LibraryFilter {
    ALL, CUSTOM, CATEGORY
}

@Composable
fun LibraryScreen(
    uiState: TasbihUiState,
    strings: AppStrings,
    onCountDhikr: (String) -> Unit,
    onSaveCustomDhikr: (
        existingId: String?,
        name: String,
        arabic: String,
        transliteration: String,
        meaning: String,
        suggestedTarget: Int,
        categories: List<DhikrCategory>,
    ) -> Boolean,
    onDeleteCustomDhikr: (String) -> Unit,
    onOpenExternalUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = uiState.preferences.lang
    var query by rememberSaveable { mutableStateOf("") }
    var filterMode by rememberSaveable { mutableStateOf(LibraryFilter.ALL) }
    var selectedCategory by rememberSaveable { mutableStateOf<DhikrCategory?>(null) }
    var inspectedItem by remember { mutableStateOf<DhikrItem?>(null) }
    var editorItem by remember { mutableStateOf<DhikrItem?>(null) }
    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    var deletingItem by remember { mutableStateOf<DhikrItem?>(null) }

    val filtered = remember(uiState.allDhikrs, query, filterMode, selectedCategory) {
        val q = query.trim().lowercase()
        uiState.allDhikrs.filter { item ->
            val matchesFilter = when (filterMode) {
                LibraryFilter.ALL -> true
                LibraryFilter.CUSTOM -> item.isCustom
                LibraryFilter.CATEGORY -> selectedCategory?.let { it in item.categories } ?: true
            }
            val matchesQuery = q.isEmpty() ||
                item.nameEn.lowercase().contains(q) ||
                item.nameBn.lowercase().contains(q) ||
                item.arabic.contains(q) ||
                item.transliteration.lowercase().contains(q) ||
                item.meaningEn.lowercase().contains(q) ||
                item.meaningBn.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(Icons.Rounded.Add, contentDescription = strings.addCustomDhikr)
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.searchDhikrHint) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.cancel)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                item {
                    FilterChip(
                        selected = filterMode == LibraryFilter.ALL,
                        onClick = {
                            filterMode = LibraryFilter.ALL
                            selectedCategory = null
                        },
                        label = { Text(strings.allCategories) },
                    )
                }
                item {
                    FilterChip(
                        selected = filterMode == LibraryFilter.CUSTOM,
                        onClick = {
                            filterMode = LibraryFilter.CUSTOM
                            selectedCategory = null
                        },
                        label = { Text(strings.customCategory) },
                    )
                }
                items(DhikrCategory.entries) { category ->
                    FilterChip(
                        selected = filterMode == LibraryFilter.CATEGORY && selectedCategory == category,
                        onClick = {
                            filterMode = LibraryFilter.CATEGORY
                            selectedCategory = category
                        },
                        label = { Text(strings.categoryLabel(category)) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 88.dp),
            ) {
                items(filtered, key = { it.id }) { item ->
                    DhikrLibraryCard(
                        item = item,
                        lang = lang,
                        strings = strings,
                        onOpenDetails = { inspectedItem = item },
                        onCountNow = { onCountDhikr(item.id) },
                        onEdit = { editorItem = item },
                        onDelete = { deletingItem = item },
                    )
                }
            }
        }
    }

    inspectedItem?.let { item ->
        DhikrDetailSheet(
            item = item,
            lang = lang,
            strings = strings,
            onCountNow = {
                inspectedItem = null
                onCountDhikr(item.id)
            },
            onOpenReference = { url ->
                if (UrlGuard.isSafeExternalUri(url)) {
                    onOpenExternalUrl(url)
                }
            },
            onDismiss = { inspectedItem = null },
        )
    }

    if (showCreateDialog || editorItem != null) {
        CustomDhikrEditorDialog(
            existing = editorItem,
            strings = strings,
            onSave = { name, arabic, translit, meaning, target, categories ->
                val ok = onSaveCustomDhikr(
                    editorItem?.id,
                    name,
                    arabic,
                    translit,
                    meaning,
                    target,
                    categories,
                )
                if (ok) {
                    showCreateDialog = false
                    editorItem = null
                }
                ok
            },
            onDismiss = {
                showCreateDialog = false
                editorItem = null
            },
        )
    }

    deletingItem?.let { item ->
        ConfirmationDialog(
            title = strings.deleteDhikrTitle,
            body = strings.deleteDhikrBody,
            confirmText = strings.delete,
            dismissText = strings.cancel,
            isDestructive = true,
            onConfirm = {
                onDeleteCustomDhikr(item.id)
                deletingItem = null
            },
            onDismiss = { deletingItem = null },
        )
    }
}

@Composable
private fun DhikrLibraryCard(
    item: DhikrItem,
    lang: LanguageMode,
    strings: AppStrings,
    onOpenDetails: () -> Unit,
    onCountNow: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val goldColor = LocalSanctuaryColors.current.gold
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetails),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = item.localizedName(lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${strings.targetLabel}: ${item.suggestedTarget}",
                    style = MaterialTheme.typography.labelMedium,
                    color = goldColor,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.arabic,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp, lineHeight = 34.sp),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
            )

            if (item.transliteration.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.transliteration,
                    style = MaterialTheme.typography.bodyMedium,
                    color = goldColor,
                )
            }

            if (item.localizedMeaning(lang).isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.localizedMeaning(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = item.localizedReference(lang),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (item.isCustom) {
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Rounded.Edit, contentDescription = strings.editCustomDhikr)
                        }
                        IconButton(onClick = onDelete) {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = strings.delete,
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                    Button(onClick = onCountNow, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.countThisDhikr)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DhikrDetailSheet(
    item: DhikrItem,
    lang: LanguageMode,
    strings: AppStrings,
    onCountNow: () -> Unit,
    onOpenReference: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val goldColor = LocalSanctuaryColors.current.gold
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Text(text = item.localizedName(lang), style = MaterialTheme.typography.titleLarge)
            Text(
                text = item.arabic,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp, lineHeight = 42.sp),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
            )
            if (item.transliteration.isNotBlank()) {
                Text(text = item.transliteration, style = MaterialTheme.typography.titleMedium, color = goldColor)
            }
            if (item.localizedMeaning(lang).isNotBlank()) {
                Text(text = item.localizedMeaning(lang), style = MaterialTheme.typography.bodyLarge)
            }
            if (item.localizedExplanation(lang).isNotBlank()) {
                Text(
                    text = item.localizedExplanation(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (item.localizedContext(lang).isNotBlank()) {
                Text(
                    text = item.localizedContext(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "${strings.referenceNote}: ${item.localizedReference(lang)}",
                style = MaterialTheme.typography.labelLarge,
                color = goldColor,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 20.dp),
            ) {
                item.referenceUrl?.let { url ->
                    OutlinedButton(onClick = { onOpenReference(url) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.referenceNote)
                    }
                }
                Button(onClick = onCountNow, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.countThisDhikr)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomDhikrEditorDialog(
    existing: DhikrItem?,
    strings: AppStrings,
    onSave: (
        name: String,
        arabic: String,
        transliteration: String,
        meaning: String,
        suggestedTarget: Int,
        categories: List<DhikrCategory>,
    ) -> Boolean,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(existing?.nameEn ?: "") }
    var arabic by remember { mutableStateOf(existing?.arabic ?: "") }
    var translit by remember { mutableStateOf(existing?.transliteration ?: "") }
    var meaning by remember { mutableStateOf(existing?.meaningEn ?: "") }
    var targetText by remember { mutableStateOf((existing?.suggestedTarget ?: 33).toString()) }
    var selectedCategories by remember {
        mutableStateOf(existing?.categories?.toSet() ?: setOf(DhikrCategory.GENERAL))
    }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (existing == null) strings.addCustomDhikr else strings.editCustomDhikr)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; showError = false },
                    label = { Text(strings.fieldName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = arabic,
                    onValueChange = { arabic = it; showError = false },
                    label = { Text(strings.fieldArabic) },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = translit,
                    onValueChange = { translit = it },
                    label = { Text(strings.fieldTransliteration) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = meaning,
                    onValueChange = { meaning = it },
                    label = { Text(strings.fieldMeaning) },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { v -> if (v.length <= 7 && v.all { it.isDigit() }) targetText = v },
                    label = { Text(strings.fieldSuggestedTarget) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DhikrCategory.entries.forEach { cat ->
                        val active = cat in selectedCategories
                        FilterChip(
                            selected = active,
                            onClick = {
                                selectedCategories = if (active && selectedCategories.size > 1) {
                                    selectedCategories - cat
                                } else {
                                    selectedCategories + cat
                                }
                            },
                            label = { Text(strings.categoryLabel(cat)) },
                        )
                    }
                }
                if (showError) {
                    Text(
                        text = strings.fieldRequiredError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = targetText.toIntOrNull()?.coerceIn(1, CounterReducer.MAX_TARGET) ?: 0
                    val saved = onSave(
                        name,
                        arabic,
                        translit,
                        meaning,
                        target,
                        selectedCategories.toList(),
                    )
                    if (!saved) showError = true
                },
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        },
    )
}
