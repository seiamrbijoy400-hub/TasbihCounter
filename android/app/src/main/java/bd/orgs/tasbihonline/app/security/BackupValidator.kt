package bd.orgs.tasbihonline.app.security

import bd.orgs.tasbihonline.app.domain.counter.CounterReducer
import bd.orgs.tasbihonline.app.domain.model.CounterState
import bd.orgs.tasbihonline.app.domain.model.CustomDhikrDto
import bd.orgs.tasbihonline.app.domain.model.DhikrCategory
import bd.orgs.tasbihonline.app.domain.model.TasbihBackupV1
import bd.orgs.tasbihonline.app.domain.model.TasbihSession
import bd.orgs.tasbihonline.app.domain.model.UserPreferences
import kotlinx.serialization.json.Json

/** Result of parsing and validating an imported JSON backup file. */
sealed interface BackupValidationResult {
    data class Valid(val backup: TasbihBackupV1) : BackupValidationResult
    data class Invalid(val reason: String) : BackupValidationResult
}

/**
 * Validates and sanitizes tasbih-online v1 backup JSON files against size limits,
 * schema versions, numeric bounds, and malicious text payloads.
 */
object BackupValidator {

    const val MAX_BACKUP_BYTES = 2 * 1024 * 1024 // 2 MB cap prevents memory exhaustion
    const val MAX_SESSIONS = 10_000
    const val MAX_CUSTOM_DHIKRS = 200
    private val VALID_INCREMENTS = setOf(1, 5, 10)

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    fun encodeBackup(backup: TasbihBackupV1): String = json.encodeToString(backup)

    fun parseAndValidate(rawJson: String): BackupValidationResult {
        if (rawJson.isBlank()) {
            return BackupValidationResult.Invalid("Backup file is empty.")
        }
        val bytes = rawJson.toByteArray(Charsets.UTF_8)
        if (bytes.size > MAX_BACKUP_BYTES) {
            return BackupValidationResult.Invalid("Backup file exceeds the 2 MB safety limit.")
        }

        val parsed = try {
            json.decodeFromString<TasbihBackupV1>(rawJson)
        } catch (ex: Exception) {
            return BackupValidationResult.Invalid("Invalid JSON backup format: ${ex.message}")
        }

        if (parsed.app != "tasbih-online") {
            return BackupValidationResult.Invalid("Unsupported backup app identifier.")
        }
        if (parsed.version != 1) {
            return BackupValidationResult.Invalid("Unsupported backup schema version: ${parsed.version}.")
        }

        val sanitizedCounter = sanitizeCounter(parsed.counter)
        val sanitizedCustom = parsed.custom
            .take(MAX_CUSTOM_DHIKRS)
            .mapNotNull { sanitizeCustomDhikr(it) }
        val sanitizedSessions = parsed.sessions
            .take(MAX_SESSIONS)
            .mapNotNull { sanitizeSession(it) }
        val sanitizedPrefs = parsed.prefs?.let { sanitizePrefs(it) }

        return BackupValidationResult.Valid(
            TasbihBackupV1(
                app = "tasbih-online",
                version = 1,
                counter = sanitizedCounter,
                sessions = sanitizedSessions,
                custom = sanitizedCustom,
                prefs = sanitizedPrefs,
            ),
        )
    }

    private fun sanitizeCounter(counter: CounterState): CounterState {
        val target = counter.target.coerceIn(CounterReducer.MIN_TARGET, CounterReducer.MAX_TARGET)
        val count = counter.count.coerceIn(0, CounterReducer.MAX_COUNT)
        val progress = CounterReducer.computeLapProgress(count, target)
        val safeId = InputSanitizer.sanitizeIdentifier(counter.dhikrId).ifBlank { "subhanallah" }
        val safeHistory = counter.history
            .takeLast(CounterReducer.MAX_UNDO_HISTORY)
            .map { it.coerceIn(0, CounterReducer.MAX_COUNT) }
        return CounterState(
            dhikrId = safeId,
            count = count,
            target = target,
            round = progress.round,
            startedAt = counter.startedAt?.takeIf { it > 0L },
            history = safeHistory,
        )
    }

    private fun sanitizeCustomDhikr(dto: CustomDhikrDto): CustomDhikrDto? {
        val id = InputSanitizer.sanitizeIdentifier(dto.id)
        val name = InputSanitizer.sanitizeText(dto.name, 80)
        val arabic = InputSanitizer.sanitizeText(dto.arabic, 250)
        if (id.isBlank() || name.isBlank() || arabic.isBlank()) return null

        val safeCategories = dto.categories
            .mapNotNull { DhikrCategory.fromId(it)?.id }
            .ifEmpty { listOf(DhikrCategory.GENERAL.id) }

        return CustomDhikrDto(
            id = id,
            name = name,
            arabic = arabic,
            transliteration = InputSanitizer.sanitizeText(dto.transliteration, 140),
            translation = InputSanitizer.sanitizeText(dto.translation, 220),
            categories = safeCategories,
            suggestedTarget = (dto.suggestedTarget ?: 33).coerceIn(1, CounterReducer.MAX_TARGET),
            custom = true,
        )
    }

    private fun sanitizeSession(session: TasbihSession): TasbihSession? {
        val id = InputSanitizer.sanitizeIdentifier(session.id)
        val dhikrId = InputSanitizer.sanitizeIdentifier(session.dhikrId).ifBlank { "subhanallah" }
        val dhikrName = InputSanitizer.sanitizeText(session.dhikrName, 80).ifBlank { dhikrId }
        if (id.isBlank()) return null
        val target = session.target.coerceIn(1, CounterReducer.MAX_TARGET)
        val count = session.count.coerceIn(0, CounterReducer.MAX_COUNT)
        val started = session.startedAt.coerceAtLeast(0L)
        val ended = session.endedAt.coerceAtLeast(started)
        return TasbihSession(
            id = id,
            dhikrId = dhikrId,
            dhikrName = dhikrName,
            count = count,
            target = target,
            startedAt = started,
            endedAt = ended,
            completed = count >= target || session.completed,
        )
    }

    private fun sanitizePrefs(prefs: UserPreferences): UserPreferences {
        return prefs.copy(
            defaultIncrement = if (prefs.defaultIncrement in VALID_INCREMENTS) prefs.defaultIncrement else 1,
            defaultTarget = prefs.defaultTarget.coerceIn(1, CounterReducer.MAX_TARGET),
            counterScale = prefs.counterScale.coerceIn(0.8f, 1.3f),
        )
    }
}
