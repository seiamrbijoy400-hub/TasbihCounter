package bd.orgs.tasbihonline.app.data.repository

import bd.orgs.tasbihonline.app.data.db.TasbihDatabaseHelper
import bd.orgs.tasbihonline.app.data.local.PreferencesRepository
import bd.orgs.tasbihonline.app.domain.catalog.DhikrCatalog
import bd.orgs.tasbihonline.app.domain.model.CounterState
import bd.orgs.tasbihonline.app.domain.model.CustomDhikrDto
import bd.orgs.tasbihonline.app.domain.model.DhikrItem
import bd.orgs.tasbihonline.app.domain.model.TasbihBackupV1
import bd.orgs.tasbihonline.app.domain.model.TasbihSession
import bd.orgs.tasbihonline.app.domain.model.TasbihStats
import bd.orgs.tasbihonline.app.domain.model.UserPreferences
import bd.orgs.tasbihonline.app.security.BackupValidationResult
import bd.orgs.tasbihonline.app.security.BackupValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.util.Calendar

/**
 * Single source of truth coordinating local SQLite persistence, DataStore settings,
 * and schema-validated JSON backup import/export.
 */
class TasbihRepository(
    private val db: TasbihDatabaseHelper,
    private val prefsRepo: PreferencesRepository,
) {
    val preferencesFlow: Flow<UserPreferences> = prefsRepo.preferencesFlow

    suspend fun loadInitialState(): Triple<CounterState, List<TasbihSession>, List<DhikrItem>> =
        withContext(Dispatchers.IO) {
            val prefs = prefsRepo.preferencesFlow.first()
            val counter = db.readActiveCounter(prefs.defaultTarget)
            val sessions = db.readSessions()
            val custom = db.readCustomDhikrs().map { it.toDomain() }
            Triple(counter, sessions, custom)
        }

    suspend fun saveCounter(state: CounterState) = withContext(Dispatchers.IO) {
        db.saveActiveCounter(state)
    }

    suspend fun recordSession(session: TasbihSession): List<TasbihSession> = withContext(Dispatchers.IO) {
        db.insertSession(session)
        db.readSessions()
    }

    suspend fun deleteSession(sessionId: String): List<TasbihSession> = withContext(Dispatchers.IO) {
        db.deleteSession(sessionId)
        db.readSessions()
    }

    suspend fun clearSessions(): List<TasbihSession> = withContext(Dispatchers.IO) {
        db.clearAllSessions()
        emptyList()
    }

    suspend fun saveCustomDhikr(dto: CustomDhikrDto, nowMs: Long): List<DhikrItem> = withContext(Dispatchers.IO) {
        db.upsertCustomDhikr(dto, nowMs)
        db.readCustomDhikrs().map { it.toDomain() }
    }

    suspend fun deleteCustomDhikr(id: String): List<DhikrItem> = withContext(Dispatchers.IO) {
        db.deleteCustomDhikr(id)
        db.readCustomDhikrs().map { it.toDomain() }
    }

    suspend fun updatePreferences(transform: (UserPreferences) -> UserPreferences) {
        prefsRepo.update(transform)
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val prefs = prefsRepo.preferencesFlow.first()
        val counter = db.readActiveCounter(prefs.defaultTarget)
        val sessions = db.readSessions()
        val custom = db.readCustomDhikrs()
        BackupValidator.encodeBackup(
            TasbihBackupV1(
                app = "tasbih-online",
                version = 1,
                counter = counter,
                sessions = sessions,
                custom = custom,
                prefs = prefs,
            ),
        )
    }

    suspend fun importBackupJson(rawJson: String, nowMs: Long): BackupValidationResult =
        withContext(Dispatchers.IO) {
            val result = BackupValidator.parseAndValidate(rawJson)
            if (result is BackupValidationResult.Valid) {
                val backup = result.backup
                db.replaceAllFromBackup(
                    counter = backup.counter,
                    sessions = backup.sessions,
                    customDhikrs = backup.custom,
                    nowMs = nowMs,
                )
                backup.prefs?.let { importedPrefs ->
                    prefsRepo.update { importedPrefs }
                }
            }
            result
        }

    fun computeStats(sessions: List<TasbihSession>, activeCounter: CounterState, nowMs: Long): TasbihStats {
        val totalFromSessions = sessions.sumOf { it.count.toLong() }
        val totalCount = totalFromSessions + activeCounter.count.toLong()
        val completedRounds = sessions.count { it.completed }
        val todayStart = startOfDayMillis(nowMs)
        val todayFromSessions = sessions
            .filter { it.endedAt >= todayStart }
            .sumOf { it.count.toLong() }
        val todayCount = todayFromSessions +
            if ((activeCounter.startedAt ?: 0L) >= todayStart) activeCounter.count.toLong() else 0L
        val activeDayBuckets = sessions.map { startOfDayMillis(it.endedAt) }.toMutableSet()
        if (activeCounter.count > 0) {
            activeDayBuckets += startOfDayMillis(activeCounter.startedAt ?: nowMs)
        }
        return TasbihStats(
            totalCount = totalCount,
            totalSessions = sessions.size,
            completedRounds = completedRounds,
            todayCount = todayCount,
            activeDays = activeDayBuckets.size,
        )
    }

    fun allDhikrs(customItems: List<DhikrItem>): List<DhikrItem> =
        DhikrCatalog.builtInItems + customItems

    private fun startOfDayMillis(timeMs: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timeMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}
