package bd.orgs.tasbihonline.app.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import bd.orgs.tasbihonline.app.domain.counter.CounterReducer
import bd.orgs.tasbihonline.app.domain.model.CounterState
import bd.orgs.tasbihonline.app.domain.model.CustomDhikrDto
import bd.orgs.tasbihonline.app.domain.model.TasbihSession
import kotlinx.serialization.json.Json

/**
 * Local SQLite database storing active counter state, completed sessions,
 * and custom dhikrs with parameterized queries, indexing, and atomic transactions.
 */
class TasbihDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION,
) {
    private val json = Json { ignoreUnknownKeys = true }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE active_counter (
                id INTEGER PRIMARY KEY CHECK (id = 1),
                dhikr_id TEXT NOT NULL,
                count INTEGER NOT NULL CHECK (count >= 0),
                target INTEGER NOT NULL CHECK (target >= 1),
                round INTEGER NOT NULL CHECK (round >= 1),
                started_at INTEGER,
                history_json TEXT NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE sessions (
                id TEXT PRIMARY KEY,
                dhikr_id TEXT NOT NULL,
                dhikr_name TEXT NOT NULL,
                count INTEGER NOT NULL CHECK (count >= 0),
                target INTEGER NOT NULL CHECK (target >= 1),
                started_at INTEGER NOT NULL,
                ended_at INTEGER NOT NULL,
                completed INTEGER NOT NULL CHECK (completed IN (0, 1))
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX idx_sessions_ended_at ON sessions(ended_at DESC)")
        db.execSQL("CREATE INDEX idx_sessions_dhikr_id ON sessions(dhikr_id)")

        db.execSQL(
            """
            CREATE TABLE custom_dhikr (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                arabic TEXT NOT NULL,
                transliteration TEXT NOT NULL,
                translation TEXT NOT NULL,
                categories_json TEXT NOT NULL,
                suggested_target INTEGER NOT NULL CHECK (suggested_target >= 1),
                created_at INTEGER NOT NULL
            )
            """.trimIndent(),
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Schema v1 baseline; future migrations will alter tables incrementally without data loss.
    }

    fun readActiveCounter(defaultTarget: Int): CounterState {
        val db = readableDatabase
        db.rawQuery(
            "SELECT dhikr_id, count, target, round, started_at, history_json FROM active_counter WHERE id = 1",
            null,
        ).use { cursor ->
            if (!cursor.moveToFirst()) {
                return CounterState(target = defaultTarget.coerceIn(1, CounterReducer.MAX_TARGET))
            }
            val dhikrId = cursor.getString(0)
            val count = cursor.getInt(1).coerceIn(0, CounterReducer.MAX_COUNT)
            val target = cursor.getInt(2).coerceIn(1, CounterReducer.MAX_TARGET)
            val round = cursor.getInt(3).coerceAtLeast(1)
            val startedAt = if (cursor.isNull(4)) null else cursor.getLong(4)
            val historyRaw = cursor.getString(5)
            val history = runCatching { json.decodeFromString<List<Int>>(historyRaw) }
                .getOrDefault(emptyList())
                .takeLast(CounterReducer.MAX_UNDO_HISTORY)
            return CounterState(
                dhikrId = dhikrId,
                count = count,
                target = target,
                round = round,
                startedAt = startedAt,
                history = history,
            )
        }
    }

    fun saveActiveCounter(state: CounterState) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("id", 1)
            put("dhikr_id", state.dhikrId)
            put("count", state.count)
            put("target", state.target)
            put("round", state.round)
            if (state.startedAt == null) putNull("started_at") else put("started_at", state.startedAt)
            put("history_json", json.encodeToString(state.history.takeLast(CounterReducer.MAX_UNDO_HISTORY)))
        }
        db.insertWithOnConflict("active_counter", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun readSessions(): List<TasbihSession> {
        val result = mutableListOf<TasbihSession>()
        readableDatabase.rawQuery(
            """
            SELECT id, dhikr_id, dhikr_name, count, target, started_at, ended_at, completed
            FROM sessions
            ORDER BY ended_at DESC
            LIMIT 5000
            """.trimIndent(),
            null,
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result += TasbihSession(
                    id = cursor.getString(0),
                    dhikrId = cursor.getString(1),
                    dhikrName = cursor.getString(2),
                    count = cursor.getInt(3),
                    target = cursor.getInt(4),
                    startedAt = cursor.getLong(5),
                    endedAt = cursor.getLong(6),
                    completed = cursor.getInt(7) == 1,
                )
            }
        }
        return result
    }

    fun insertSession(session: TasbihSession) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            upsertSessionRow(db, session)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun deleteSession(sessionId: String) {
        writableDatabase.delete("sessions", "id = ?", arrayOf(sessionId))
    }

    fun clearAllSessions() {
        writableDatabase.delete("sessions", null, null)
    }

    fun readCustomDhikrs(): List<CustomDhikrDto> {
        val result = mutableListOf<CustomDhikrDto>()
        readableDatabase.rawQuery(
            """
            SELECT id, name, arabic, transliteration, translation, categories_json, suggested_target
            FROM custom_dhikr
            ORDER BY created_at DESC
            """.trimIndent(),
            null,
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val cats = runCatching { json.decodeFromString<List<String>>(cursor.getString(5)) }
                    .getOrDefault(listOf("general"))
                result += CustomDhikrDto(
                    id = cursor.getString(0),
                    name = cursor.getString(1),
                    arabic = cursor.getString(2),
                    transliteration = cursor.getString(3),
                    translation = cursor.getString(4),
                    categories = cats,
                    suggestedTarget = cursor.getInt(6),
                    custom = true,
                )
            }
        }
        return result
    }

    fun upsertCustomDhikr(dto: CustomDhikrDto, nowMs: Long) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("id", dto.id)
            put("name", dto.name)
            put("arabic", dto.arabic)
            put("transliteration", dto.transliteration)
            put("translation", dto.translation)
            put("categories_json", json.encodeToString(dto.categories))
            put("suggested_target", (dto.suggestedTarget ?: 33).coerceIn(1, CounterReducer.MAX_TARGET))
            put("created_at", nowMs)
        }
        db.insertWithOnConflict("custom_dhikr", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun deleteCustomDhikr(id: String) {
        writableDatabase.delete("custom_dhikr", "id = ?", arrayOf(id))
    }

    fun replaceAllFromBackup(
        counter: CounterState,
        sessions: List<TasbihSession>,
        customDhikrs: List<CustomDhikrDto>,
        nowMs: Long,
    ) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("sessions", null, null)
            db.delete("custom_dhikr", null, null)

            val counterValues = ContentValues().apply {
                put("id", 1)
                put("dhikr_id", counter.dhikrId)
                put("count", counter.count)
                put("target", counter.target)
                put("round", counter.round)
                if (counter.startedAt == null) putNull("started_at") else put("started_at", counter.startedAt)
                put("history_json", json.encodeToString(counter.history.takeLast(CounterReducer.MAX_UNDO_HISTORY)))
            }
            db.insertWithOnConflict("active_counter", null, counterValues, SQLiteDatabase.CONFLICT_REPLACE)

            sessions.forEach { upsertSessionRow(db, it) }
            customDhikrs.forEachIndexed { idx, dto ->
                val values = ContentValues().apply {
                    put("id", dto.id)
                    put("name", dto.name)
                    put("arabic", dto.arabic)
                    put("transliteration", dto.transliteration)
                    put("translation", dto.translation)
                    put("categories_json", json.encodeToString(dto.categories))
                    put("suggested_target", (dto.suggestedTarget ?: 33).coerceIn(1, CounterReducer.MAX_TARGET))
                    put("created_at", nowMs - idx)
                }
                db.insertWithOnConflict("custom_dhikr", null, values, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun upsertSessionRow(db: SQLiteDatabase, session: TasbihSession) {
        val values = ContentValues().apply {
            put("id", session.id)
            put("dhikr_id", session.dhikrId)
            put("dhikr_name", session.dhikrName)
            put("count", session.count)
            put("target", session.target)
            put("started_at", session.startedAt)
            put("ended_at", session.endedAt)
            put("completed", if (session.completed) 1 else 0)
        }
        db.insertWithOnConflict("sessions", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    companion object {
        private const val DATABASE_NAME = "tasbih_online.db"
        private const val DATABASE_VERSION = 1
    }
}
