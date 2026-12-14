package bd.orgs.tasbihonline.app.domain.counter

import bd.orgs.tasbihonline.app.domain.model.CounterState
import bd.orgs.tasbihonline.app.domain.model.LapProgress

/** Pure state transitions and dial calculations for the Tasbih counter. */
object CounterReducer {

    const val MAX_UNDO_HISTORY = 50
    const val MAX_COUNT = 10_000_000
    const val MIN_TARGET = 1
    const val MAX_TARGET = 1_000_000
    const val LAP_PALETTE_SIZE = 7

    /** Increments [state] by [amount] while tracking undo history and round completion. */
    fun increment(state: CounterState, amount: Int, nowMs: Long): Pair<CounterState, Boolean> {
        if (amount <= 0) return state to false
        val nextCount = (state.count.toLong() + amount).coerceAtMost(MAX_COUNT.toLong()).toInt()
        if (nextCount == state.count) return state to false

        val safeTarget = state.target.coerceIn(MIN_TARGET, MAX_TARGET)
        val completedRound = crossedRoundBoundary(state.count, nextCount, safeTarget)
        val progress = computeLapProgress(nextCount, safeTarget)
        val nextState = state.copy(
            count = nextCount,
            target = safeTarget,
            round = progress.round,
            startedAt = state.startedAt ?: nowMs,
            history = pushHistory(state.history, state.count),
        )
        return nextState to completedRound
    }

    /** Decrements [state] by 1 without going below zero, recording undo history. */
    fun decrement(state: CounterState): CounterState {
        if (state.count <= 0) return state
        val nextCount = state.count - 1
        val safeTarget = state.target.coerceIn(MIN_TARGET, MAX_TARGET)
        val progress = computeLapProgress(nextCount, safeTarget)
        return state.copy(
            count = nextCount,
            round = progress.round,
            history = pushHistory(state.history, state.count),
        )
    }

    /** Restores the previous count from undo history, if available. */
    fun undo(state: CounterState): CounterState {
        val lastCount = state.history.lastOrNull() ?: return state
        val clamped = lastCount.coerceIn(0, MAX_COUNT)
        val safeTarget = state.target.coerceIn(MIN_TARGET, MAX_TARGET)
        val progress = computeLapProgress(clamped, safeTarget)
        return state.copy(
            count = clamped,
            round = progress.round,
            history = state.history.dropLast(1),
        )
    }

    /** Updates the target count while keeping the current count intact. */
    fun setTarget(state: CounterState, newTarget: Int): CounterState {
        val safeTarget = newTarget.coerceIn(MIN_TARGET, MAX_TARGET)
        val progress = computeLapProgress(state.count, safeTarget)
        return state.copy(
            target = safeTarget,
            round = progress.round,
        )
    }

    /** Switches the active dhikr and optionally adopts its suggested target when count is 0. */
    fun switchDhikr(state: CounterState, dhikrId: String, suggestedTarget: Int): CounterState {
        val nextTarget = if (state.count == 0) {
            suggestedTarget.coerceIn(MIN_TARGET, MAX_TARGET)
        } else {
            state.target.coerceIn(MIN_TARGET, MAX_TARGET)
        }
        return CounterState(
            dhikrId = dhikrId,
            count = 0,
            target = nextTarget,
            round = 1,
            startedAt = null,
            history = emptyList(),
        )
    }

    /** Resets count and history to zero for the current dhikr. */
    fun reset(state: CounterState): CounterState {
        return CounterState(
            dhikrId = state.dhikrId,
            count = 0,
            target = state.target.coerceIn(MIN_TARGET, MAX_TARGET),
            round = 1,
            startedAt = null,
            history = emptyList(),
        )
    }

    /** Computes current lap/round, step inside lap, ratio [0..1], and lap color index [0..6]. */
    fun computeLapProgress(count: Int, target: Int): LapProgress {
        val safeTarget = target.coerceIn(MIN_TARGET, MAX_TARGET)
        if (count <= 0) {
            return LapProgress(round = 1, step = 0, ratio = 0f, colorIndex = 0)
        }
        val round = ((count - 1) / safeTarget) + 1
        val step = ((count - 1) % safeTarget) + 1
        val ratio = step.toFloat() / safeTarget.toFloat()
        val colorIndex = (round - 1) % LAP_PALETTE_SIZE
        return LapProgress(round = round, step = step, ratio = ratio, colorIndex = colorIndex)
    }

    /** True when advancing from [oldCount] to [newCount] crosses a target multiple. */
    fun crossedRoundBoundary(oldCount: Int, newCount: Int, target: Int): Boolean {
        return target > 0 && newCount > oldCount && (newCount / target) > (oldCount / target)
    }

    private fun pushHistory(history: List<Int>, value: Int): List<Int> {
        return (history + value).takeLast(MAX_UNDO_HISTORY)
    }
}
