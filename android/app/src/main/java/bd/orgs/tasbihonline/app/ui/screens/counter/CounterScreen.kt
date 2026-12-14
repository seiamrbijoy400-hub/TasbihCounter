package bd.orgs.tasbihonline.app.ui.screens.counter

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bd.orgs.tasbihonline.app.domain.counter.CounterReducer
import bd.orgs.tasbihonline.app.domain.model.LanguageMode
import bd.orgs.tasbihonline.app.ui.components.DhikrSelectorSheet
import bd.orgs.tasbihonline.app.ui.components.TasbihDial
import bd.orgs.tasbihonline.app.ui.i18n.AppStrings
import bd.orgs.tasbihonline.app.ui.state.TasbihUiState
import bd.orgs.tasbihonline.app.ui.theme.LocalSanctuaryColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CounterScreen(
    uiState: TasbihUiState,
    strings: AppStrings,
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
    modifier: Modifier = Modifier,
) {
    val prefs = uiState.preferences
    val counter = uiState.counter
    val activeDhikr = uiState.activeDhikr
    val lapProgress = CounterReducer.computeLapProgress(counter.count, counter.target)
    val goldColor = LocalSanctuaryColors.current.gold

    var showDhikrSheet by rememberSaveable { mutableStateOf(false) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    var showCustomTargetDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        // Top Utility Row: Dhikr Selector + After-Prayer Preset + Language Toggle
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Surface(
                onClick = { showDhikrSheet = true },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = activeDhikr.localizedName(prefs.lang),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = strings.selectDhikr,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            AssistChip(
                onClick = onToggleLanguage,
                label = { Text(if (prefs.lang == LanguageMode.EN) "বাংলা" else "EN") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // After-Prayer Sequence Quick Pill
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(),
        ) {
            val stepIdx = uiState.afterPrayerStepIndex
            if (stepIdx != null) {
                FilterChip(
                    selected = true,
                    onClick = onExitAfterPrayer,
                    label = { Text("${strings.afterPrayerFlow} · ${stepIdx + 1}/4") },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.cancel,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                )
            } else {
                AssistChip(
                    onClick = onStartAfterPrayer,
                    label = { Text(strings.afterPrayerFlow) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = goldColor,
                        )
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Active Dhikr Card: Arabic kept distinct from transliteration & meaning
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
            ) {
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
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = activeDhikr.transliteration,
                        style = MaterialTheme.typography.titleMedium,
                        color = goldColor,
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
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Interactive Circular Tasbih Dial
        TasbihDial(
            count = counter.count,
            target = counter.target,
            lapProgress = lapProgress,
            scaleFactor = prefs.counterScale,
            reducedMotion = prefs.reducedMotion,
            roundLabel = strings.roundLabel,
            tapHint = strings.tapToCount,
            onTap = onIncrement,
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = strings.tapToCount,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Correction & Reset Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = onDecrement,
                enabled = counter.count > 0,
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(strings.decrease)
            }

            OutlinedButton(
                onClick = onUndo,
                enabled = counter.history.isNotEmpty(),
            ) {
                Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(strings.undo)
            }

            OutlinedButton(
                onClick = { showResetDialog = true },
                enabled = counter.count > 0,
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(strings.reset)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Step (+1 / +5 / +10) & Target (33 / 99 / 100 / Custom) Controls
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = strings.stepLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 5, 10).forEach { step ->
                            FilterChip(
                                selected = uiState.activeStepIncrement == step,
                                onClick = { onSetStep(step) },
                                label = { Text("+$step") },
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${strings.targetLabel}: ${counter.target}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        listOf(33, 99, 100).forEach { preset ->
                            FilterChip(
                                selected = counter.target == preset,
                                onClick = { onSetTarget(preset) },
                                label = { Text(preset.toString()) },
                            )
                        }
                        val isCustom = counter.target !in setOf(33, 99, 100)
                        FilterChip(
                            selected = isCustom,
                            onClick = { showCustomTargetDialog = true },
                            label = {
                                Text(if (isCustom) "${strings.customTarget} (${counter.target})" else strings.customTarget)
                            },
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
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
            onDismiss = { showDhikrSheet = false },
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
