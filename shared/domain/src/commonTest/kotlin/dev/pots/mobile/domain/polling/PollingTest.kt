package dev.pots.mobile.domain.polling

import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class PollingTest {
    @Test
    fun theDelayDoublesUpToTheMaximum() {
        val schedule = PollingSchedule(initial = 1.seconds, max = 5.seconds)

        assertEquals(listOf(1, 2, 4, 5, 5), (1..5).map { schedule.delayBefore(it).inWholeSeconds.toInt() })
    }

    @Test
    fun aScheduleNeedsAPositiveInitialDelayNotAboveTheMaximum() {
        assertFailsWith<IllegalArgumentException> { PollingSchedule(initial = 0.seconds) }
        assertFailsWith<IllegalArgumentException> { PollingSchedule(initial = 6.seconds, max = 5.seconds) }
    }

    @Test
    fun emitsEveryValueAndCompletesOnTheFirstFinalOne() =
        runTest {
            val answers = ArrayDeque(listOf("REQUESTED", "REQUESTED", "SETTLED", "never read"))

            pollUntil(isFinal = { it == "SETTLED" }) { answers.removeFirst() }.test {
                assertEquals("REQUESTED", awaitItem())
                assertEquals("REQUESTED", awaitItem())
                assertEquals("SETTLED", awaitItem())
                awaitComplete()
            }

            assertEquals(listOf("never read"), answers.toList())
            // Waited 1 s and then 2 s between the three reads.
            assertEquals(3_000, currentTime)
        }

    @Test
    fun doesNotWaitWhenTheFirstValueIsAlreadyFinal() =
        runTest {
            pollUntil(isFinal = { true }) { "FILLED" }.test {
                assertEquals("FILLED", awaitItem())
                awaitComplete()
            }

            assertEquals(0, currentTime)
        }

    @Test
    fun stopsFetchingWhenTheCollectorStops() =
        runTest {
            var reads = 0

            pollUntil(isFinal = { false }) { ++reads }.test {
                assertEquals(1, awaitItem())
                assertEquals(2, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }

            assertEquals(2, reads)
        }

    @Test
    fun aFailedFetchEndsTheFlowWithThatFailure() =
        runTest {
            pollUntil<String>(isFinal = { false }) { error("backend down") }.test {
                assertEquals("backend down", awaitError().message)
            }
        }
}
