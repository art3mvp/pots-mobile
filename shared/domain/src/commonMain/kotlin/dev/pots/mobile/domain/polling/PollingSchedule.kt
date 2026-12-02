package dev.pots.mobile.domain.polling

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * How long to wait between two polls: [initial] at first, doubling each time up to [max].
 * Deposits and orders usually complete within seconds, so the first polls are quick; one that
 * takes longer is asked about less and less often.
 */
data class PollingSchedule(
    val initial: Duration = 1.seconds,
    val max: Duration = 5.seconds,
) {
    init {
        require(initial.isPositive() && max >= initial) { "Need 0 < initial <= max" }
    }

    /** The wait before poll number [attempt], counting the first repeat as 1. */
    fun delayBefore(attempt: Int): Duration {
        var wait = initial
        repeat(attempt - 1) { wait = minOf(wait * 2, max) }
        return wait
    }
}
