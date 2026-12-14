package bd.orgs.tasbihonline.app.domain.model

import kotlinx.serialization.Serializable

/** Active counter state persisted locally and synced with backup schema v1. */
@Serializable
data class CounterState(
    val dhikrId: String = "subhanallah",
    val count: Int = 0,
    val target: Int = 33,
    val round: Int = 1,
    val startedAt: Long? = null,
    val history: List<Int> = emptyList(),
)

/** Derived dial progress values calculated from [CounterState]. */
data class LapProgress(
    val round: Int,
    val step: Int,
    val ratio: Float,
    val colorIndex: Int,
)

/** Saved dhikr counting session stored in local SQLite history. */
@Serializable
data class TasbihSession(
    val id: String,
    val dhikrId: String,
    val dhikrName: String,
    val count: Int,
    val target: Int,
    val startedAt: Long,
    val endedAt: Long,
    val completed: Boolean,
)

/** Aggregated usage statistics computed from local [TasbihSession] records. */
data class TasbihStats(
    val totalCount: Long = 0L,
    val totalSessions: Int = 0,
    val completedRounds: Int = 0,
    val todayCount: Long = 0L,
    val activeDays: Int = 0,
)
