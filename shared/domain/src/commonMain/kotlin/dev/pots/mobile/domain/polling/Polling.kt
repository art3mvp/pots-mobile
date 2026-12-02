package dev.pots.mobile.domain.polling

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Asks for a value again and again until it reaches a final state. The backend completes
 * deposits and orders in the background, so this is how a screen follows them.
 *
 * The flow emits every value it reads, completes after the first final one and stops as soon as
 * its collector does. A failure of [fetch] ends the flow with that exception.
 *
 * @param isFinal whether a value is one that will not change any more.
 * @param fetch reads the current value.
 */
fun <T> pollUntil(
    isFinal: (T) -> Boolean,
    schedule: PollingSchedule = PollingSchedule(),
    fetch: suspend () -> T,
): Flow<T> =
    flow {
        var attempt = 0
        while (true) {
            val value = fetch()
            emit(value)
            if (isFinal(value)) return@flow
            attempt++
            delay(schedule.delayBefore(attempt))
        }
    }
