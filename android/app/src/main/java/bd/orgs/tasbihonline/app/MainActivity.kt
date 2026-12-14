package bd.orgs.tasbihonline.app

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import bd.orgs.tasbihonline.app.domain.model.LanguageMode
import bd.orgs.tasbihonline.app.domain.model.ThemeMode
import bd.orgs.tasbihonline.app.security.BackupValidator
import bd.orgs.tasbihonline.app.security.UrlGuard
import bd.orgs.tasbihonline.app.ui.i18n.AppStrings
import bd.orgs.tasbihonline.app.ui.navigation.TasbihDestination
import bd.orgs.tasbihonline.app.ui.screens.counter.CounterScreen
import bd.orgs.tasbihonline.app.ui.screens.history.HistoryScreen
import bd.orgs.tasbihonline.app.ui.screens.library.LibraryScreen
import bd.orgs.tasbihonline.app.ui.screens.quran.QuranScreen
import bd.orgs.tasbihonline.app.ui.screens.settings.SettingsScreen
import bd.orgs.tasbihonline.app.ui.state.TasbihUiState
import bd.orgs.tasbihonline.app.ui.state.TasbihViewModel
import bd.orgs.tasbihonline.app.ui.theme.TasbihOnlineTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private val viewModel: TasbihViewModel by viewModels {
        TasbihViewModel.provideFactory(application as TasbihApplication)
    }

    private var activeDestinationForKeys: TasbihDestination = TasbihDestination.COUNTER

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition { !viewModel.uiState.value.isReady }

        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = when (uiState.preferences.theme) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> systemDark
            }

            LaunchedEffect(isDark) {
                val barStyle = if (isDark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            TasbihOnlineTheme(
                themeMode = uiState.preferences.theme,
                highContrast = uiState.preferences.highContrast,
            ) {
                TasbihAppShell(
                    uiState = uiState,
                    viewModel = viewModel,
                    onDestinationChanged = { dest ->
                        activeDestinationForKeys = dest
                    },
                    onKeepScreenOnChanged = { keepOn ->
                        if (keepOn) {
                            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        } else {
                            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        }
                    },
                    onLaunchExternalUri = { safeUrl ->
                        openExternalBrowser(safeUrl)
                    },
                )
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val uiState = viewModel.uiState.value
        val handleVolume = uiState.preferences.volumeButtonCounting &&
            activeDestinationForKeys == TasbihDestination.COUNTER &&
            event?.repeatCount == 0

        if (handleVolume && (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN)) {
            viewModel.increment()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun openExternalBrowser(url: String) {
        if (!UrlGuard.isSafeExternalUri(url)) return
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
        }
        runCatching {
            startActivity(Intent.createChooser(intent, null))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbihAppShell(
    uiState: TasbihUiState,
    viewModel: TasbihViewModel,
    onDestinationChanged: (TasbihDestination) -> Unit,
    onKeepScreenOnChanged: (Boolean) -> Unit,
    onLaunchExternalUri: (String) -> Unit,
) {
    val strings = AppStrings.forLanguage(uiState.preferences.lang)
    var currentDestination by rememberSaveable { mutableStateOf(TasbihDestination.COUNTER) }
    var isFocusMode by rememberSaveable { mutableStateOf(false) }
    var pendingExternalUrl by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = currentDestination == TasbihDestination.COUNTER && isFocusMode) {
        isFocusMode = false
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val isDarkTheme = when (uiState.preferences.theme) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    LaunchedEffect(currentDestination, uiState.preferences.wakeLock) {
        onDestinationChanged(currentDestination)
        onKeepScreenOnChanged(
            uiState.preferences.wakeLock && currentDestination == TasbihDestination.COUNTER,
        )
    }

    LaunchedEffect(uiState.statusBanner) {
        val msg = uiState.statusBanner ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeStatusBanner()
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        val jsonPayload = viewModel.buildBackupJson()
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(jsonPayload.toByteArray(Charsets.UTF_8))
                        } ?: error("Cannot open destination file")
                    }.isSuccess
                }
                viewModel.showMessage(if (ok) strings.exportSuccess else "${strings.backupFailedPrefix}Write failed")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val readResult = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            val buffer = ByteArray(BackupValidator.MAX_BACKUP_BYTES + 1)
                            var totalRead = 0
                            while (totalRead < buffer.size) {
                                val read = input.read(buffer, totalRead, buffer.size - totalRead)
                                if (read <= 0) break
                                totalRead += read
                            }
                            if (totalRead > BackupValidator.MAX_BACKUP_BYTES) {
                                error("File exceeds 2 MB limit")
                            }
                            String(buffer, 0, totalRead, Charsets.UTF_8)
                        } ?: error("Unable to open file")
                    }
                }
                readResult.onSuccess { rawJson ->
                    viewModel.importBackupJson(rawJson, strings.importSuccess, strings.backupFailedPrefix)
                }.onFailure { err ->
                    viewModel.showMessage("${strings.backupFailedPrefix}${err.message ?: "Read failed"}")
                }
            }
        }
    }

    val navItems = listOf(
        NavItem(TasbihDestination.COUNTER, strings.navCounter, Icons.Rounded.TouchApp),
        NavItem(TasbihDestination.LIBRARY, strings.navLibrary, Icons.Rounded.Book),
        NavItem(TasbihDestination.QURAN, strings.navQuran, Icons.Rounded.MenuBook),
        NavItem(TasbihDestination.HISTORY, strings.navHistory, Icons.Rounded.History),
        NavItem(TasbihDestination.SETTINGS, strings.navSettings, Icons.Rounded.Settings),
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (currentDestination != TasbihDestination.COUNTER) {
                    TopAppBar(
                        title = {
                            Text(
                                text = strings.appTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                        ),
                    )
                }
            },
            bottomBar = {
                AnimatedVisibility(
                    visible = !useRail && !(currentDestination == TasbihDestination.COUNTER && isFocusMode),
                ) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        navItems.forEach { item ->
                            NavigationBarItem(
                                selected = currentDestination == item.destination,
                                onClick = {
                                    isFocusMode = false
                                    currentDestination = item.destination
                                },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label, maxLines = 1) },
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail && !(currentDestination == TasbihDestination.COUNTER && isFocusMode)) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        navItems.forEach { item ->
                            NavigationRailItem(
                                selected = currentDestination == item.destination,
                                onClick = {
                                    isFocusMode = false
                                    currentDestination = item.destination
                                },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label, maxLines = 1) },
                            )
                        }
                    }
                }

                when (currentDestination) {
                    TasbihDestination.COUNTER -> CounterScreen(
                        uiState = uiState,
                        strings = strings,
                        isFocusMode = isFocusMode,
                        onToggleFocusMode = { isFocusMode = !isFocusMode },
                        onIncrement = { viewModel.increment() },
                        onDecrement = { viewModel.decrement() },
                        onUndo = { viewModel.undo() },
                        onReset = { save -> viewModel.resetCounter(save) },
                        onSelectDhikr = { id -> viewModel.selectDhikr(id) },
                        onSetStep = { step -> viewModel.setStepIncrement(step) },
                        onSetTarget = { target -> viewModel.setTarget(target) },
                        onStartAfterPrayer = { viewModel.startAfterPrayerSequence() },
                        onExitAfterPrayer = { viewModel.exitAfterPrayerSequence() },
                        onToggleLanguage = {
                            val next = if (uiState.preferences.lang == LanguageMode.EN) {
                                LanguageMode.BN
                            } else {
                                LanguageMode.EN
                            }
                            viewModel.updateLanguage(next)
                        },
                        onOpenExternalUrl = { url -> pendingExternalUrl = url },
                        modifier = Modifier.weight(1f),
                    )
                    TasbihDestination.LIBRARY -> LibraryScreen(
                        uiState = uiState,
                        strings = strings,
                        onCountDhikr = { id ->
                            viewModel.selectDhikr(id)
                            currentDestination = TasbihDestination.COUNTER
                        },
                        onSaveCustomDhikr = viewModel::saveCustomDhikr,
                        onDeleteCustomDhikr = viewModel::deleteCustomDhikr,
                        onOpenExternalUrl = { url -> pendingExternalUrl = url },
                        modifier = Modifier.weight(1f),
                    )
                    TasbihDestination.QURAN -> QuranScreen(
                        uiState = uiState,
                        strings = strings,
                        isDarkTheme = isDarkTheme,
                        onOpenExternalUrl = { url -> pendingExternalUrl = url },
                        onSecurityBlock = { viewModel.showMessage(strings.securityBlockedBody) },
                        modifier = Modifier.weight(1f),
                    )
                    TasbihDestination.HISTORY -> HistoryScreen(
                        uiState = uiState,
                        strings = strings,
                        onDeleteSession = viewModel::deleteSession,
                        onClearAll = viewModel::clearAllSessions,
                        modifier = Modifier.weight(1f),
                    )
                    TasbihDestination.SETTINGS -> SettingsScreen(
                        uiState = uiState,
                        strings = strings,
                        onUpdateTheme = viewModel::updateTheme,
                        onUpdateLanguage = viewModel::updateLanguage,
                        onUpdatePreferences = viewModel::updatePreferences,
                        onExportBackup = {
                            exportLauncher.launch("tasbih-online-backup.json")
                        },
                        onImportBackup = {
                            importLauncher.launch(arrayOf("application/json", "text/plain"))
                        },
                        onOpenOfficialSite = {
                            pendingExternalUrl = BuildConfig.SITE_BASE_URL
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    pendingExternalUrl?.let { url ->
        AlertDialog(
            onDismissRequest = { pendingExternalUrl = null },
            title = { Text(strings.externalLinkTitle) },
            text = { Text("${strings.externalLinkBody}\n\n$url") },
            confirmButton = {
                Button(
                    onClick = {
                        pendingExternalUrl = null
                        onLaunchExternalUri(url)
                    },
                ) {
                    Text(strings.openInBrowser)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingExternalUrl = null }) {
                    Text(strings.cancel)
                }
            },
        )
    }
}

private data class NavItem(
    val destination: TasbihDestination,
    val label: String,
    val icon: ImageVector,
)
