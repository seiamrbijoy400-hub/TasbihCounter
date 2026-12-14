package bd.orgs.tasbihonline.app.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import bd.orgs.tasbihonline.app.TasbihApplication
import bd.orgs.tasbihonline.app.data.local.OfflineQuranRepository
import bd.orgs.tasbihonline.app.data.repository.TasbihRepository
import bd.orgs.tasbihonline.app.domain.catalog.DhikrCatalog
import bd.orgs.tasbihonline.app.domain.counter.CounterReducer
import bd.orgs.tasbihonline.app.domain.model.CounterState
import bd.orgs.tasbihonline.app.domain.model.CustomDhikrDto
import bd.orgs.tasbihonline.app.domain.model.DhikrCategory
import bd.orgs.tasbihonline.app.domain.model.DhikrItem
import bd.orgs.tasbihonline.app.domain.model.LanguageMode
import bd.orgs.tasbihonline.app.domain.model.OfflineQuranBundle
import bd.orgs.tasbihonline.app.domain.model.TasbihSession
import bd.orgs.tasbihonline.app.domain.model.TasbihStats
import bd.orgs.tasbihonline.app.domain.model.ThemeMode
import bd.orgs.tasbihonline.app.domain.model.UserPreferences
import bd.orgs.tasbihonline.app.security.BackupValidationResult
import bd.orgs.tasbihonline.app.security.InputSanitizer
import bd.orgs.tasbihonline.app.util.FeedbackController
import bd.orgs.tasbihonline.app.util.NetworkMonitor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class TasbihUiState(
    val isReady: Boolean = false,
    val counter: CounterState = CounterState(),
    val sessions: List<TasbihSession> = emptyList(),
    val customDhikrs: List<DhikrItem> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val stats: TasbihStats = TasbihStats(),
    val offlineQuran: OfflineQuranBundle? = null,
    val isOnline: Boolean = true,
    val activeStepIncrement: Int = 1,
    val afterPrayerStepIndex: Int? = null,
    val statusBanner: String? = null,
) {
    val allDhikrs: List<DhikrItem>
        get() = DhikrCatalog.builtInItems + customDhikrs

    val activeDhikr: DhikrItem
        get() = DhikrCatalog.findById(counter.dhikrId, customDhikrs)
}

/** Central ViewModel coordinating offline SQLite state, preferences, feedback, and backups. */
class TasbihViewModel(
    private val repository: TasbihRepository,
    private val offlineQuranRepository: OfflineQuranRepository,
    private val feedback: FeedbackController,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TasbihUiState())
    val uiState: StateFlow<TasbihUiState> = _uiState.asStateFlow()

    private val afterPrayerSequence = listOf(
        "subhanallah" to 33,
        "alhamdulillah" to 33,
        "allahuakbar" to 33,
        "la-ilaha" to 1,
    )

    init {
        viewModelScope.launch {
            val (counter, sessions, custom) = repository.loadInitialState()
            val quran = runCatching { offlineQuranRepository.loadBundle() }.getOrNull()
            _uiState.update { current ->
                current.copy(
                    isReady = true,
                    counter = counter,
                    sessions = sessions,
                    customDhikrs = custom,
                    offlineQuran = quran,
                    stats = repository.computeStats(sessions, counter, System.currentTimeMillis()),
                )
            }
        }
        viewModelScope.launch {
            repository.preferencesFlow.collect { prefs ->
                _uiState.update { current ->
                    current.copy(
                        preferences = prefs,
                        activeStepIncrement = prefs.defaultIncrement,
                    )
                }
            }
        }
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                _uiState.update { it.copy(isOnline = online) }
            }
        }
    }

    fun increment(amount: Int = _uiState.value.activeStepIncrement) {
        val current = _uiState.value
        val now = System.currentTimeMillis()
        val (nextCounter, roundCompleted) = CounterReducer.increment(current.counter, amount, now)
        if (nextCounter == current.counter) return

        feedback.triggerCountFeedback(
            vibrationEnabled = current.preferences.vibration,
            soundEnabled = current.preferences.sound,
            roundCompleted = roundCompleted,
        )

        val stepIdx = current.afterPrayerStepIndex
        if (stepIdx != null && nextCounter.count >= nextCounter.target) {
            completeAfterPrayerStep(current, nextCounter, stepIdx, now)
        } else {
            updateCounterAndPersist(nextCounter, now)
        }
    }

    private fun completeAfterPrayerStep(
        current: TasbihUiState,
        completedCounter: CounterState,
        stepIdx: Int,
        now: Long,
    ) {
        val session = buildSession(current, completedCounter, now, completed = true)

        val nextStepIdx = stepIdx + 1
        val (nextCounter, nextStepState) = if (nextStepIdx < afterPrayerSequence.size) {
            val (nextId, nextTarget) = afterPrayerSequence[nextStepIdx]
            CounterState(dhikrId = nextId, count = 0, target = nextTarget, round = 1) to nextStepIdx
        } else {
            CounterReducer.reset(completedCounter) to null
        }

        viewModelScope.launch {
            val updatedSessions = repository.recordSession(session)
            repository.saveCounter(nextCounter)
            _uiState.update {
                it.copy(
                    counter = nextCounter,
                    sessions = updatedSessions,
                    afterPrayerStepIndex = nextStepState,
                    stats = repository.computeStats(updatedSessions, nextCounter, now),
                )
            }
        }
    }

    fun decrement() {
        val next = CounterReducer.decrement(_uiState.value.counter)
        if (next != _uiState.value.counter) {
            updateCounterAndPersist(next, System.currentTimeMillis())
        }
    }

    fun undo() {
        val next = CounterReducer.undo(_uiState.value.counter)
        if (next != _uiState.value.counter) {
            updateCounterAndPersist(next, System.currentTimeMillis())
        }
    }

    fun setStepIncrement(step: Int) {
        val valid = if (step in setOf(1, 5, 10)) step else 1
        _uiState.update { it.copy(activeStepIncrement = valid) }
        viewModelScope.launch {
            repository.updatePreferences { it.copy(defaultIncrement = valid) }
        }
    }

    fun setTarget(target: Int) {
        val next = CounterReducer.setTarget(_uiState.value.counter, target)
        updateCounterAndPersist(next, System.currentTimeMillis())
    }

    fun startAfterPrayerSequence() {
        val current = _uiState.value
        val now = System.currentTimeMillis()
        val (firstId, firstTarget) = afterPrayerSequence.first()
        val nextCounter = CounterState(dhikrId = firstId, count = 0, target = firstTarget, round = 1)
        viewModelScope.launch {
            val sessions = maybeArchiveCurrentCounter(current, now)
            repository.saveCounter(nextCounter)
            _uiState.update {
                it.copy(
                    counter = nextCounter,
                    sessions = sessions,
                    afterPrayerStepIndex = 0,
                    stats = repository.computeStats(sessions, nextCounter, now),
                )
            }
        }
    }

    fun exitAfterPrayerSequence() {
        _uiState.update { it.copy(afterPrayerStepIndex = null) }
    }

    fun selectDhikr(dhikrId: String) {
        val current = _uiState.value
        val targetItem = DhikrCatalog.findById(dhikrId, current.customDhikrs)
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            val sessions = maybeArchiveCurrentCounter(current, now)
            val nextCounter = CounterReducer.switchDhikr(
                state = current.counter.copy(count = 0),
                dhikrId = targetItem.id,
                suggestedTarget = targetItem.suggestedTarget,
            )
            repository.saveCounter(nextCounter)
            _uiState.update {
                it.copy(
                    counter = nextCounter,
                    sessions = sessions,
                    afterPrayerStepIndex = null,
                    stats = repository.computeStats(sessions, nextCounter, now),
                )
            }
        }
    }

    fun resetCounter(saveToHistory: Boolean) {
        val current = _uiState.value
        val now = System.currentTimeMillis()
        val nextCounter = CounterReducer.reset(current.counter)

        viewModelScope.launch {
            val updatedSessions = if (saveToHistory && current.counter.count > 0) {
                val session = buildSession(
                    current = current,
                    counter = current.counter,
                    now = now,
                    completed = current.counter.count >= current.counter.target,
                )
                repository.recordSession(session)
            } else {
                current.sessions
            }
            repository.saveCounter(nextCounter)
            _uiState.update {
                it.copy(
                    counter = nextCounter,
                    sessions = updatedSessions,
                    afterPrayerStepIndex = null,
                    stats = repository.computeStats(updatedSessions, nextCounter, now),
                )
            }
        }
    }

    fun saveCustomDhikr(
        existingId: String?,
        name: String,
        arabic: String,
        transliteration: String,
        meaning: String,
        suggestedTarget: Int,
        categories: List<DhikrCategory>,
    ): Boolean {
        val cleanName = InputSanitizer.sanitizeText(name, 80)
        val cleanArabic = InputSanitizer.sanitizeText(arabic, 250)
        if (cleanName.isBlank() || cleanArabic.isBlank() || suggestedTarget < 1) {
            return false
        }
        val id = existingId?.let { InputSanitizer.sanitizeIdentifier(it) }
            ?.takeIf { it.isNotBlank() }
            ?: ("custom-${UUID.randomUUID().toString().take(8)}")

        val dto = CustomDhikrDto(
            id = id,
            name = cleanName,
            arabic = cleanArabic,
            transliteration = InputSanitizer.sanitizeText(transliteration, 140),
            translation = InputSanitizer.sanitizeText(meaning, 220),
            categories = categories.ifEmpty { listOf(DhikrCategory.GENERAL) }.map { it.id },
            suggestedTarget = suggestedTarget.coerceIn(1, CounterReducer.MAX_TARGET),
            custom = true,
        )

        viewModelScope.launch {
            val updatedCustom = repository.saveCustomDhikr(dto, System.currentTimeMillis())
            _uiState.update { it.copy(customDhikrs = updatedCustom) }
        }
        return true
    }

    fun deleteCustomDhikr(id: String) {
        viewModelScope.launch {
            val updatedCustom = repository.deleteCustomDhikr(id)
            val current = _uiState.value
            val nextCounter = if (current.counter.dhikrId == id) {
                CounterReducer.switchDhikr(current.counter.copy(count = 0), "subhanallah", 33)
                    .also { repository.saveCounter(it) }
            } else {
                current.counter
            }
            _uiState.update {
                it.copy(
                    customDhikrs = updatedCustom,
                    counter = nextCounter,
                )
            }
        }
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            val updated = repository.deleteSession(sessionId)
            val current = _uiState.value
            _uiState.update {
                it.copy(
                    sessions = updated,
                    stats = repository.computeStats(updated, current.counter, System.currentTimeMillis()),
                )
            }
        }
    }

    fun clearAllSessions() {
        viewModelScope.launch {
            val updated = repository.clearSessions()
            val current = _uiState.value
            _uiState.update {
                it.copy(
                    sessions = updated,
                    stats = repository.computeStats(updated, current.counter, System.currentTimeMillis()),
                )
            }
        }
    }

    fun updateTheme(mode: ThemeMode) {
        viewModelScope.launch { repository.updatePreferences { it.copy(theme = mode) } }
    }

    fun updateLanguage(lang: LanguageMode) {
        viewModelScope.launch { repository.updatePreferences { it.copy(lang = lang) } }
    }

    fun updatePreferences(transform: (UserPreferences) -> UserPreferences) {
        viewModelScope.launch { repository.updatePreferences(transform) }
    }

    suspend fun buildBackupJson(): String = repository.exportBackupJson()

    fun importBackupJson(rawJson: String, successMsg: String, errorPrefix: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            when (val res = repository.importBackupJson(rawJson, now)) {
                is BackupValidationResult.Valid -> {
                    val (counter, sessions, custom) = repository.loadInitialState()
                    _uiState.update {
                        it.copy(
                            counter = counter,
                            sessions = sessions,
                            customDhikrs = custom,
                            stats = repository.computeStats(sessions, counter, now),
                            statusBanner = successMsg,
                        )
                    }
                }
                is BackupValidationResult.Invalid -> {
                    _uiState.update { it.copy(statusBanner = "$errorPrefix${res.reason}") }
                }
            }
        }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(statusBanner = message) }
    }

    fun consumeStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    private fun updateCounterAndPersist(nextCounter: CounterState, now: Long) {
        _uiState.update {
            it.copy(
                counter = nextCounter,
                stats = repository.computeStats(it.sessions, nextCounter, now),
            )
        }
        viewModelScope.launch { repository.saveCounter(nextCounter) }
    }

    private suspend fun maybeArchiveCurrentCounter(current: TasbihUiState, now: Long): List<TasbihSession> {
        if (!current.preferences.autoSave || current.counter.count <= 0) {
            return current.sessions
        }
        val session = buildSession(
            current = current,
            counter = current.counter,
            now = now,
            completed = current.counter.count >= current.counter.target,
        )
        return repository.recordSession(session)
    }

    private fun buildSession(
        current: TasbihUiState,
        counter: CounterState,
        now: Long,
        completed: Boolean,
    ): TasbihSession {
        val dhikr = DhikrCatalog.findById(counter.dhikrId, current.customDhikrs)
        return TasbihSession(
            id = UUID.randomUUID().toString(),
            dhikrId = dhikr.id,
            dhikrName = dhikr.localizedName(current.preferences.lang),
            count = counter.count,
            target = counter.target,
            startedAt = counter.startedAt ?: now,
            endedAt = now,
            completed = completed,
        )
    }

    companion object {
        fun provideFactory(app: TasbihApplication): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return TasbihViewModel(
                        repository = app.tasbihRepository,
                        offlineQuranRepository = app.offlineQuranRepository,
                        feedback = app.feedbackController,
                        networkMonitor = app.networkMonitor,
                    ) as T
                }
            }
    }
}
