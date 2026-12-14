package bd.orgs.tasbihonline.app.domain.counter

import bd.orgs.tasbihonline.app.domain.model.CounterState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CounterReducerTest {

    @Test
    fun increment_advancesCountAndDetectsRoundCompletion() {
        var state = CounterState(dhikrId = "subhanallah", count = 32, target = 33, round = 1, startedAt = 100L)
        val (next, completed) = CounterReducer.increment(state, amount = 1, nowMs = 200L)
        assertEquals(33, next.count)
        assertEquals(1, next.round)
        assertTrue(completed)
        assertEquals(listOf(32), next.history)

        val (lap2, completedLap2) = CounterReducer.increment(next, amount = 1, nowMs = 300L)
        assertEquals(34, lap2.count)
        assertEquals(2, lap2.round)
        assertFalse(completedLap2)
    }

    @Test
    fun increment_capsUndoHistoryAtMax() {
        var state = CounterState(target = 33)
        for (i in 1..75) {
            state = CounterReducer.increment(state, 1, i.toLong()).first
        }
        assertEquals(75, state.count)
        assertEquals(CounterReducer.MAX_UNDO_HISTORY, state.history.size)
        assertEquals(25, state.history.first())
        assertEquals(74, state.history.last())
    }

    @Test
    fun decrementAndUndo_neverGoBelowZero() {
        val empty = CounterState(count = 0, target = 33)
        assertEquals(0, CounterReducer.decrement(empty).count)
        assertEquals(0, CounterReducer.undo(empty).count)

        val (step1, _) = CounterReducer.increment(empty, 5, 1000L)
        val (step2, _) = CounterReducer.increment(step1, 5, 2000L)
        val dec = CounterReducer.decrement(step2)
        assertEquals(9, dec.count)

        val undone = CounterReducer.undo(dec)
        assertEquals(10, undone.count)
    }

    @Test
    fun reset_clearsCountHistoryAndStartTimestamp() {
        val populated = CounterState(
            dhikrId = "alhamdulillah",
            count = 15,
            target = 33,
            round = 1,
            startedAt = 12345L,
            history = listOf(13, 14),
        )
        val reset = CounterReducer.reset(populated)
        assertEquals("alhamdulillah", reset.dhikrId)
        assertEquals(0, reset.count)
        assertEquals(33, reset.target)
        assertEquals(1, reset.round)
        assertNull(reset.startedAt)
        assertTrue(reset.history.isEmpty())
    }

    @Test
    fun computeLapProgress_handlesZeroAndBoundaries() {
        val zero = CounterReducer.computeLapProgress(0, 33)
        assertEquals(1, zero.round)
        assertEquals(0, zero.step)
        assertEquals(0f, zero.ratio, 0.001f)

        val exact33 = CounterReducer.computeLapProgress(33, 33)
        assertEquals(1, exact33.round)
        assertEquals(33, exact33.step)
        assertEquals(1f, exact33.ratio, 0.001f)

        val next34 = CounterReducer.computeLapProgress(34, 33)
        assertEquals(2, next34.round)
        assertEquals(1, next34.step)
    }
}
