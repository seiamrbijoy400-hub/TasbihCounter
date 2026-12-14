package bd.orgs.tasbihonline.app.ui.screens.counter

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bd.orgs.tasbihonline.app.domain.counter.CounterReducer
import bd.orgs.tasbihonline.app.domain.model.DhikrItem
import bd.orgs.tasbihonline.app.domain.model.LanguageMode
import bd.orgs.tasbihonline.app.security.UrlGuard
import bd.orgs.tasbihonline.app.ui.components.DhikrSelectorSheet
import bd.orgs.tasbihonline.app.ui.components.TasbihDial
import bd.orgs.tasbihonline.app.ui.i18n.AppStrings
import bd.orgs.tasbihonline.app.ui.state.TasbihUiState
import bd.orgs.tasbihonline.app.ui.theme.LocalSanctuaryColors

@Composable
fun CounterScreen(
    uiState: TasbihUiState,
    strings: AppStrings,
    isFocusMode: Boolean,
    onToggleFocusMode: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onUndo: () -> Unit,
    onReset: (saveToHistory: Boolean) -> Unit,
    onSelectDhikr: (String) -> Unit,
    onSetStep: (Int) -> Unit,
    onSetTarget: (Int) -> Unit,
    onStartAfterPrayer: () -> Unit,
    onExitAfterPrayer: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenExternalUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val prefs = uiState.preferences
    val counter = uiState.counter
    val activeDhikr = uiState.activeDhikr
    val lapProgress = CounterReducer.computeLapProgress(counter.count, counter.target)
    val extraColors = LocalSanctuaryColors.current
    val lapColor = extraColors.lapColors[lapProgress.colorIndex % extraColors.lapColors.size]

    var showTargetMenu by remember { mutableStateOf(false) }
    var showStepMenu by remember { mutableStateOf(false) }
    var showDhikrSheet by rememberSaveable { mutableStateOf(false) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    var showCustomTargetDialog by rememberSaveable { mutableStateOf(false) }
    var showInfoSheet by rememberSaveable { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        // Subtle concentric ripples radiating gently behind the counter
        val ringStrokeColor = MaterialTheme.colorScheme.outline
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.56f)
            val maxRadius = size.maxDimension * 0.68f
            val step = 36.dp.toPx()
            var r = 120.dp.toPx()
            while (r < maxRadius) {
                drawCircle(
                    color = ringStrokeColor.copy(alpha = 0.16f),
                    radius = r,
                    center = center,
                    style = Stroke(width = 1.dp.toPx()),
                )
                r += step
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            // Compact Top Segmented Utility Bar (Target | Step | Select | Reset | Info)
            if (!isFocusMode) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    modifier = Modifier.widthIn(max = 380.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.height(44.dp),
                    ) {
                        // 1. Target Dropdown
                        Box {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clickable { showTargetMenu = true }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RadioButtonChecked,
                                    contentDescription = strings.targetLabel,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = counter.target.toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Medium,
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            DropdownMenu(
                                expanded = showTargetMenu,
                                onDismissRequest = { showTargetMenu = false },
                            ) {
                                listOf(33, 99, 100, 1000).forEach { preset ->
                                    DropdownMenuItem(
                                        text = { Text(preset.toString()) },
                                        trailingIcon = {
                                            if (counter.target == preset) {
                                                Icon(Icons.Rounded.Check, contentDescription = null)
                                            }
                                        },
                                        onClick = {
                                            onSetTarget(preset)
                                            showTargetMenu = false
                                        },
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("${strings.customTarget}…") },
                                    onClick = {
                                        showTargetMenu = false
                                        showCustomTargetDialog = true
                                    },
                                )
                            }
                        }

                        BarDivider()

                        // 2. Step Increment Dropdown
                        Box {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clickable { showStepMenu = true }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    text = "+${uiState.activeStepIncrement}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Medium,
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ExpandMore,
                                    contentDescription = strings.stepLabel,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            DropdownMenu(
                                expanded = showStepMenu,
                                onDismissRequest = { showStepMenu = false },
                            ) {
                                listOf(1, 5, 10).forEach { step ->
                                    DropdownMenuItem(
                                        text = { Text("+$step") },
                                        trailingIcon = {
                                            if (uiState.activeStepIncrement == step) {
                                                Icon(Icons.Rounded.Check, contentDescription = null)
                                            }
                                        },
                                        onClick = {
                                            onSetStep(step)
                                            showStepMenu = false
                                        },
                                    )
                                }
                            }
                        }

                        BarDivider()

                        // 3. Edit / Select Dhikr
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clickable { showDhikrSheet = true }
                                .padding(horizontal = 13.dp, vertical = 10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = strings.selectDhikr,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp),
                            )
                        }

                        BarDivider()

                        // 4. Reset Counter
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable(enabled = counter.count > 0) { showResetDialog = true }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = strings.reset,
                                tint = if (counter.count > 0) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                },
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "0",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (counter.count > 0) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                },
                            )
                        }

                        BarDivider()

                        // 5. Info / Details / Language
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .clickable { showInfoSheet = true }
                                .padding(horizontal = 13.dp, vertical = 10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = strings.meaningAndReference,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(0.9f, fill = true))

            // Active Dhikr Header (mirrors screenshot hierarchy)
            Text(
                text = strings.digitalTasbihLabel,
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = activeDhikr.localizedName(prefs.lang),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = activeDhikr.arabic,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 30.sp,
                    lineHeight = 42.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )

            if (prefs.showTransliteration && activeDhikr.transliteration.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = activeDhikr.transliteration,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
            }

            if (prefs.showTranslation && activeDhikr.localizedMeaning(prefs.lang).isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = activeDhikr.localizedMeaning(prefs.lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Giant Tabular Count Readout
            val safeScale = prefs.counterScale.coerceIn(0.85f, 1.25f)
            Text(
                text = counter.count.toString(),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = (70f * safeScale).sp,
                    lineHeight = (76f * safeScale).sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )

            val subtitle = buildString {
                append("${strings.ofTargetLabel} ${counter.target}")
                if (lapProgress.round > 1) {
                    append(" · ${strings.roundLabel} ${lapProgress.round}")
                }
                uiState.afterPrayerStepIndex?.let { idx ->
                    append(" · ${idx + 1}/4")
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = if (lapProgress.round > 1) lapColor else MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Central '+' Ring Tap Dial
            TasbihDial(
                count = counter.count,
                target = counter.target,
                lapProgress = lapProgress,
                scaleFactor = prefs.counterScale,
                reducedMotion = prefs.reducedMotion,
                ofTargetLabel = strings.ofTargetLabel,
                roundLabel = strings.roundLabel,
                tapHint = strings.tapToCount,
                onTap = onIncrement,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = strings.tapToCount,
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.8.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.weight(1f, fill = true))
            Spacer(modifier = Modifier.height(18.dp))

            // Bottom Circular Action Row: Decrease · Undo · Focus
            Row(
                horizontalArrangement = Arrangement.spacedBy(36.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                CircleActionButton(
                    icon = Icons.Rounded.Remove,
                    label = strings.decrease,
                    enabled = counter.count > 0,
                    active = false,
                    onClick = onDecrement,
                )
                CircleActionButton(
                    icon = Icons.AutoMirrored.Rounded.Undo,
                    label = strings.undo,
                    enabled = counter.history.isNotEmpty(),
                    active = false,
                    onClick = onUndo,
                )
                CircleActionButton(
                    icon = if (isFocusMode) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    label = strings.focusLabel,
                    enabled = true,
                    active = isFocusMode,
                    onClick = onToggleFocusMode,
                )
            }

            if (!isFocusMode) {
                Spacer(modifier = Modifier.height(10.dp))
                TextButton(onClick = { showInfoSheet = true }) {
                    Text(
                        text = strings.meaningAndReference,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showDhikrSheet) {
        DhikrSelectorSheet(
            items = uiState.allDhikrs,
            selectedId = counter.dhikrId,
            language = prefs.lang,
            strings = strings,
            onSelect = {
                onSelectDhikr(it.id)
                showDhikrSheet = false
            },
            onStartAfterPrayer = {
                onStartAfterPrayer()
                showDhikrSheet = false
            },
            onDismiss = { showDhikrSheet = false },
        )
    }

    if (showInfoSheet) {
        CounterDhikrInfoSheet(
            item = activeDhikr,
            lang = prefs.lang,
            strings = strings,
            afterPrayerActive = uiState.afterPrayerStepIndex != null,
            onToggleLanguage = onToggleLanguage,
            onToggleAfterPrayer = {
                if (uiState.afterPrayerStepIndex != null) {
                    onExitAfterPrayer()
                } else {
                    onStartAfterPrayer()
                }
                showInfoSheet = false
            },
            onOpenReference = { url ->
                if (UrlGuard.isSafeExternalUri(url)) {
                    onOpenExternalUrl(url)
                }
            },
            onDismiss = { showInfoSheet = false },
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(strings.resetDialogTitle) },
            text = { Text(strings.resetDialogBody) },
            confirmButton = {
                Button(
                    onClick = {
                        onReset(true)
                        showResetDialog = false
                    },
                ) {
                    Text(strings.resetAndSave)
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = { showResetDialog = false }) {
                        Text(strings.cancel)
                    }
                    OutlinedButton(
                        onClick = {
                            onReset(false)
                            showResetDialog = false
                        },
                    ) {
                        Text(strings.resetWithoutSaving)
                    }
                }
            },
        )
    }

    if (showCustomTargetDialog) {
        CustomTargetDialog(
            initialTarget = counter.target,
            strings = strings,
            onSave = {
                onSetTarget(it)
                showCustomTargetDialog = false
            },
            onDismiss = { showCustomTargetDialog = false },
        )
    }
}

@Composable
private fun BarDivider() {
    VerticalDivider(
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
        modifier = Modifier.height(22.dp),
    )
}

@Composable
private fun CircleActionButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    active: Boolean,
    onClick: () -> Unit,
) {
    val container = when {
        active -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        active -> MaterialTheme.colorScheme.primary
        enabled -> MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    }
    val tint = when {
        active -> MaterialTheme.colorScheme.primary
        enabled -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            shape = CircleShape,
            color = container,
            border = BorderStroke(1.dp, borderColor),
            shadowElevation = if (enabled) 1.dp else 0.dp,
            modifier = Modifier.size(48.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CounterDhikrInfoSheet(
    item: DhikrItem,
    lang: LanguageMode,
    strings: AppStrings,
    afterPrayerActive: Boolean,
    onToggleLanguage: () -> Unit,
    onToggleAfterPrayer: () -> Unit,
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
                .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = item.localizedName(lang),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(onClick = onToggleLanguage) {
                    Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == LanguageMode.EN) "বাংলা" else "English")
                }
            }

            Text(
                text = item.arabic,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp, lineHeight = 40.sp),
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
                    .padding(top = 6.dp, bottom = 20.dp),
            ) {
                OutlinedButton(
                    onClick = onToggleAfterPrayer,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(if (afterPrayerActive) strings.cancel else strings.afterPrayerFlow)
                }
                item.referenceUrl?.let { url ->
                    Button(
                        onClick = { onOpenReference(url) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(strings.referenceNote)
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomTargetDialog(
    initialTarget: Int,
    strings: AppStrings,
    onSave: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var input by remember { mutableStateOf(initialTarget.toString()) }
    val parsed = input.trim().toIntOrNull()
    val valid = parsed != null && parsed in CounterReducer.MIN_TARGET..CounterReducer.MAX_TARGET

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.setTargetTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.enterPositiveNumber, style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = input,
                    onValueChange = { next ->
                        if (next.length <= 7 && next.all { it.isDigit() }) {
                            input = next
                        }
                    },
                    singleLine = true,
                    isError = input.isNotEmpty() && !valid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { parsed?.let(onSave) },
                enabled = valid,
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
