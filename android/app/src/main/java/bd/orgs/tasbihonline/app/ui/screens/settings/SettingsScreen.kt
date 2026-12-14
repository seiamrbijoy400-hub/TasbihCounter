package bd.orgs.tasbihonline.app.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bd.orgs.tasbihonline.app.BuildConfig
import bd.orgs.tasbihonline.app.domain.model.LanguageMode
import bd.orgs.tasbihonline.app.domain.model.ThemeMode
import bd.orgs.tasbihonline.app.domain.model.UserPreferences
import bd.orgs.tasbihonline.app.ui.i18n.AppStrings
import bd.orgs.tasbihonline.app.ui.state.TasbihUiState
import bd.orgs.tasbihonline.app.ui.theme.LocalSanctuaryColors
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    uiState: TasbihUiState,
    strings: AppStrings,
    onUpdateTheme: (ThemeMode) -> Unit,
    onUpdateLanguage: (LanguageMode) -> Unit,
    onUpdatePreferences: ((UserPreferences) -> UserPreferences) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onOpenOfficialSite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val prefs = uiState.preferences
    val goldColor = LocalSanctuaryColors.current.gold

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(16.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        // 1. Appearance & Language
        item {
            SectionCard(title = strings.settingsAppearance) {
                Text(strings.languageLabel, style = MaterialTheme.typography.labelLarge)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = prefs.lang == LanguageMode.EN,
                        onClick = { onUpdateLanguage(LanguageMode.EN) },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                    ) { Text("English") }
                    SegmentedButton(
                        selected = prefs.lang == LanguageMode.BN,
                        onClick = { onUpdateLanguage(LanguageMode.BN) },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                    ) { Text("বাংলা") }
                }

                Spacer(Modifier.height(6.dp))
                Text(strings.themeLabel, style = MaterialTheme.typography.labelLarge)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ThemeMode.entries.forEachIndexed { idx, mode ->
                        val label = when (mode) {
                            ThemeMode.DARK -> strings.themeDark
                            ThemeMode.LIGHT -> strings.themeLight
                            ThemeMode.SYSTEM -> strings.themeSystem
                        }
                        SegmentedButton(
                            selected = prefs.theme == mode,
                            onClick = { onUpdateTheme(mode) },
                            shape = SegmentedButtonDefaults.itemShape(idx, ThemeMode.entries.size),
                        ) { Text(label) }
                    }
                }

                ToggleRow(
                    title = strings.highContrastLabel,
                    checked = prefs.highContrast,
                    onCheckedChange = { checked -> onUpdatePreferences { it.copy(highContrast = checked) } },
                )
                ToggleRow(
                    title = strings.reducedMotionLabel,
                    checked = prefs.reducedMotion,
                    onCheckedChange = { checked -> onUpdatePreferences { it.copy(reducedMotion = checked) } },
                )
            }
        }

        // 2. Counter & Ergonomics
        item {
            SectionCard(title = strings.settingsCounter) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(strings.defaultIncrementLabel, style = MaterialTheme.typography.bodyLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 5, 10).forEach { step ->
                            FilterChip(
                                selected = prefs.defaultIncrement == step,
                                onClick = { onUpdatePreferences { it.copy(defaultIncrement = step) } },
                                label = { Text("+$step") },
                            )
                        }
                    }
                }

                ToggleRow(
                    title = strings.vibrationLabel,
                    checked = prefs.vibration,
                    onCheckedChange = { checked -> onUpdatePreferences { it.copy(vibration = checked) } },
                )
                ToggleRow(
                    title = strings.soundLabel,
                    checked = prefs.sound,
                    onCheckedChange = { checked -> onUpdatePreferences { it.copy(sound = checked) } },
                )
                ToggleRow(
                    title = strings.wakeLockLabel,
                    checked = prefs.wakeLock,
                    onCheckedChange = { checked -> onUpdatePreferences { it.copy(wakeLock = checked) } },
                )
                ToggleRow(
                    title = strings.volumeButtonLabel,
                    checked = prefs.volumeButtonCounting,
                    onCheckedChange = { checked -> onUpdatePreferences { it.copy(volumeButtonCounting = checked) } },
                )
                ToggleRow(
                    title = strings.showTranslitLabel,
                    checked = prefs.showTransliteration,
                    onCheckedChange = { checked -> onUpdatePreferences { it.copy(showTransliteration = checked) } },
                )
                ToggleRow(
                    title = strings.showTranslationLabel,
                    checked = prefs.showTranslation,
                    onCheckedChange = { checked -> onUpdatePreferences { it.copy(showTranslation = checked) } },
                )

                val pct = (prefs.counterScale * 100).roundToInt()
                Text(
                    text = "${strings.counterScaleLabel}: $pct%",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Slider(
                    value = prefs.counterScale,
                    onValueChange = { scale ->
                        onUpdatePreferences { it.copy(counterScale = scale.coerceIn(0.8f, 1.3f)) }
                    },
                    valueRange = 0.8f..1.3f,
                )
            }
        }

        // 3. Backup & Restore
        item {
            SectionCard(title = strings.settingsBackup) {
                Text(
                    text = strings.backupHelpText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(onClick = onExportBackup, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.exportBackup)
                    }
                    OutlinedButton(onClick = onImportBackup, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.importBackup)
                    }
                }
            }
        }

        // 4. Privacy, Security & About
        item {
            SectionCard(title = strings.settingsPrivacyAbout) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.privacySummaryTitle, style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    text = strings.privacySummaryBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = goldColor)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.securityHighlightsTitle, style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    text = strings.securityHighlightsBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                OutlinedButton(
                    onClick = onOpenOfficialSite,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.onlineSiteButton)
                }

                Text(
                    text = "${strings.appTitle} v${BuildConfig.VERSION_NAME} (${BuildConfig.APPLICATION_ID})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
