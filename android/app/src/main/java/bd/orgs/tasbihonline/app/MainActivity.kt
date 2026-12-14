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
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
import bd.orgs.tasbihonline.app.ui.components.HardenedSiteWebView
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

enum class AppExperienceMode {
    LIVE_SITE,
    NATIVE_OFFLINE,
}

class MainActivity : ComponentActivity() {

    private val viewModel: TasbihViewModel by viewModels {
        TasbihViewModel.provideFactory(application as TasbihApplication)
    }

    private var activeDestinationForKeys: TasbihDestination = TasbihDestination.COUNTER
    private var activeModeForKeys: AppExperienceMode = AppExperienceMode.LIVE_SITE
    private var launchCommand by mutableStateOf<LaunchCommand?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition { !viewModel.uiState.value.isReady }

        enableEdgeToEdge()
        launchCommand = parseLaunchIntent(intent)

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
                    launchCommand = launchCommand,
                    onConsumeLaunchCommand = { launchCommand = null },
                    onStateForKeysChanged = { mode, dest ->
                        activeModeForKeys = mode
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
                    onExitApp = { finish() },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        launchCommand = parseLaunchIntent(intent)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val uiState = viewModel.uiState.value
        val handleVolume = uiState.preferences.volumeButtonCounting &&
            activeModeForKeys == AppExperienceMode.NATIVE_OFFLINE &&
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

    private fun parseLaunchIntent(intent: Intent?): LaunchCommand? {
        return when (intent?.action) {
            ACTION_OFFLINE_COUNTER -> LaunchCommand(AppExperienceMode.NATIVE_OFFLINE, TasbihDestination.COUNTER)
            ACTION_OFFLINE_QURAN -> LaunchCommand(AppExperienceMode.NATIVE_OFFLINE, TasbihDestination.QURAN)
            ACTION_SETTINGS -> LaunchCommand(AppExperienceMode.NATIVE_OFFLINE, TasbihDestination.SETTINGS)
            else -> null
        }
    }

    companion object {
        const val ACTION_OFFLINE_COUNTER = "bd.orgs.tasbihonline.app.ACTION_OFFLINE_COUNTER"
        const val ACTION_OFFLINE_QURAN = "bd.orgs.tasbihonline.app.ACTION_OFFLINE_QURAN"
        const val ACTION_SETTINGS = "bd.orgs.tasbihonline.app.ACTION_SETTINGS"
    }
}

data class LaunchCommand(
    val mode: AppExperienceMode,
    val destination: TasbihDestination,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbihAppShell(
    uiState: TasbihUiState,
    viewModel: TasbihViewModel,
    launchCommand: LaunchCommand?,
    onConsumeLaunchCommand: () -> Unit,
    onStateForKeysChanged: (AppExperienceMode, TasbihDestination) -> Unit,
    onKeepScreenOnChanged: (Boolean) -> Unit,
    onLaunchExternalUri: (String) -> Unit,
    onExitApp: () -> Unit,
) {
    val strings = AppStrings.forLanguage(uiState.preferences.lang)
    var experienceMode by rememberSaveable { mutableStateOf(AppExperienceMode.LIVE_SITE) }
    var currentDestination by rememberSaveable { mutableStateOf(TasbihDestination.COUNTER) }
    var isFocusMode by rememberSaveable { mutableStateOf(false) }
    var offlineFallbackTriggered by rememberSaveable { mutableStateOf(false) }
    var liveReloadTrigger by remember { mutableIntStateOf(0) }
    var showLiveMenuDialog by remember { mutableStateOf(false) }
    var pendingExternalUrl by remember { mutableStateOf<String?>(null) }
    var pendingExportJsonPayload by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val isDarkTheme = when (uiState.preferences.theme) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    LaunchedEffect(launchCommand) {
        val cmd = launchCommand ?: return@LaunchedEffect
        experienceMode = cmd.mode
        currentDestination = cmd.destination
        isFocusMode = false
        onConsumeLaunchCommand()
    }

    LaunchedEffect(experienceMode, currentDestination, uiState.preferences.wakeLock) {
        onStateForKeysChanged(experienceMode, currentDestination)
        val keepOn = uiState.preferences.wakeLock &&
            (experienceMode == AppExperienceMode.LIVE_SITE || currentDestination == TasbihDestination.COUNTER)
        onKeepScreenOnChanged(keepOn)
    }

    LaunchedEffect(uiState.statusBanner) {
        val msg = uiState.statusBanner ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeStatusBanner()
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val customPayload = pendingExportJsonPayload
        pendingExportJsonPayload = null
        if (uri != null) {
            coroutineScope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        val jsonPayload = customPayload ?: viewModel.buildBackupJson()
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

    val requestWebOrNativeExport: (String, String) -> Unit = { suggestedName, payload ->
        if (payload.toByteArray(Charsets.UTF_8).size <= BackupValidator.MAX_BACKUP_BYTES) {
            pendingExportJsonPayload = payload
            exportLauncher.launch(suggestedName)
        } else {
            viewModel.showMessage("${strings.backupFailedPrefix}Backup exceeds 2 MB limit")
        }
    }

    if (experienceMode == AppExperienceMode.LIVE_SITE) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background),
            ) {
                HardenedSiteWebView(
                    url = "${BuildConfig.SITE_BASE_URL}/",
                    isOnline = uiState.isOnline,
                    isDarkTheme = isDarkTheme,
                    reloadTrigger = liveReloadTrigger,
                    onOpenExternalUrl = { url -> pendingExternalUrl = url },
                    onSecurityBlock = { viewModel.showMessage(strings.securityBlockedBody) },
                    onMainFrameError = {
                        offlineFallbackTriggered = true
                        experienceMode = AppExperienceMode.NATIVE_OFFLINE
                        currentDestination = TasbihDestination.COUNTER
                    },
                    onRequestExportJson = requestWebOrNativeExport,
                    onRootBackPressed = { showLiveMenuDialog = true },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    } else {
        BackHandler(enabled = currentDestination == TasbihDestination.COUNTER && isFocusMode) {
            isFocusMode = false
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
                            actions = {
                                if (uiState.isOnline) {
                                    TextButton(
                                        onClick = {
                                            offlineFallbackTriggered = false
                                            experienceMode = AppExperienceMode.LIVE_SITE
                                        },
                                    ) {
                                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.liveSiteAction)
                                    }
                                }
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
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if ((offlineFallbackTriggered || uiState.isOnline) && !isFocusMode && currentDestination == TasbihDestination.COUNTER) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = if (uiState.isOnline) Icons.Rounded.Lock else Icons.Rounded.WifiOff,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp),
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (uiState.isOnline) strings.liveSiteAction else strings.offlineModeAction,
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        offlineFallbackTriggered = false
                                        experienceMode = AppExperienceMode.LIVE_SITE
                                        liveReloadTrigger++
                                    },
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.liveSiteAction)
                                }
                            }
                        }
                    }

                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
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
                                onRequestExportJson = requestWebOrNativeExport,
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
                                    pendingExportJsonPayload = null
                                    exportLauncher.launch("tasbih-online-backup.json")
                                },
                                onImportBackup = {
                                    importLauncher.launch(arrayOf("application/json", "text/plain"))
                                },
                                onOpenOfficialSite = {
                                    experienceMode = AppExperienceMode.LIVE_SITE
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLiveMenuDialog) {
        AlertDialog(
            onDismissRequest = { showLiveMenuDialog = false },
            title = { Text(strings.liveOptionsTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(strings.keepScreenOnAction, style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = uiState.preferences.wakeLock,
                            onCheckedChange = { checked ->
                                viewModel.updatePreferences { it.copy(wakeLock = checked) }
                            },
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            showLiveMenuDialog = false
                            liveReloadTrigger++
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.reloadLiveAction)
                    }
                    OutlinedButton(
                        onClick = {
                            showLiveMenuDialog = false
                            offlineFallbackTriggered = false
                            experienceMode = AppExperienceMode.NATIVE_OFFLINE
                            currentDestination = TasbihDestination.COUNTER
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.WifiOff, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.offlineModeAction)
                    }
                    OutlinedButton(
                        onClick = {
                            showLiveMenuDialog = false
                            experienceMode = AppExperienceMode.NATIVE_OFFLINE
                            currentDestination = TasbihDestination.SETTINGS
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.settingsPrivacyAbout)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLiveMenuDialog = false
                        onExitApp()
                    },
                ) {
                    Text(strings.exitAppAction)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLiveMenuDialog = false }) {
                    Text(strings.cancel)
                }
            },
        )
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
