package bd.orgs.tasbihonline.app.security

import bd.orgs.tasbihonline.app.domain.model.CounterState
import bd.orgs.tasbihonline.app.domain.model.CustomDhikrDto
import bd.orgs.tasbihonline.app.domain.model.TasbihBackupV1
import bd.orgs.tasbihonline.app.domain.model.TasbihSession
import bd.orgs.tasbihonline.app.domain.model.UserPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupValidatorTest {

    @Test
    fun encodeAndParse_roundTripsValidBackup() {
        val backup = TasbihBackupV1(
            app = "tasbih-online",
            version = 1,
            counter = CounterState(dhikrId = "subhanallah", count = 12, target = 33, round = 1),
            sessions = listOf(
                TasbihSession(
                    id = "s1",
                    dhikrId = "subhanallah",
                    dhikrName = "SubhanAllah",
                    count = 33,
                    target = 33,
                    startedAt = 1000L,
                    endedAt = 2000L,
                    completed = true,
                ),
            ),
            custom = listOf(
                CustomDhikrDto(
                    id = "custom1",
                    name = "Test Dhikr",
                    arabic = "سُبْحَانَ اللَّهِ",
                    suggestedTarget = 99,
                ),
            ),
            prefs = UserPreferences(defaultIncrement = 5),
        )

        val encoded = BackupValidator.encodeBackup(backup)
        val result = BackupValidator.parseAndValidate(encoded)
        assertTrue(result is BackupValidationResult.Valid)
        val parsed = (result as BackupValidationResult.Valid).backup
        assertEquals(12, parsed.counter.count)
        assertEquals(1, parsed.sessions.size)
        assertEquals(1, parsed.custom.size)
        assertEquals(5, parsed.prefs?.defaultIncrement)
    }

    @Test
    fun parseAndValidate_rejectsOversizedAndInvalidSchema() {
        val oversized = "x".repeat(BackupValidator.MAX_BACKUP_BYTES + 10)
        assertTrue(BackupValidator.parseAndValidate(oversized) is BackupValidationResult.Invalid)

        val wrongApp = """{"app":"other-app","version":1,"counter":{"dhikrId":"x","count":1,"target":33,"round":1}}"""
        assertTrue(BackupValidator.parseAndValidate(wrongApp) is BackupValidationResult.Invalid)

        val wrongVersion = """{"app":"tasbih-online","version":99,"counter":{"dhikrId":"x","count":1,"target":33,"round":1}}"""
        assertTrue(BackupValidator.parseAndValidate(wrongVersion) is BackupValidationResult.Invalid)
    }

    @Test
    fun parseAndValidate_sanitizesHtmlAndBounds() {
        val maliciousJson = """
            {
              "app": "tasbih-online",
              "version": 1,
              "counter": {"dhikrId": "subhanallah<script>", "count": 999999999, "target": 0, "round": -5},
              "custom": [
                {"id": "c1", "name": "<b>My Dhikr</b>", "arabic": "سُبْحَانَ اللَّهِ<img src=x>", "suggestedTarget": 5000000}
              ],
              "prefs": {"defaultIncrement": 999, "counterScale": 9.5}
            }
        """.trimIndent()

        val result = BackupValidator.parseAndValidate(maliciousJson) as BackupValidationResult.Valid
        val b = result.backup
        assertEquals(1, b.counter.target)
        assertFalse(b.counter.dhikrId.contains("<"))
        assertEquals("My Dhikr", b.custom.first().name)
        assertFalse(b.custom.first().arabic.contains("<"))
        assertEquals(1, b.prefs?.defaultIncrement)
        assertEquals(1.3f, b.prefs?.counterScale ?: 0f, 0.001f)
    }
}
