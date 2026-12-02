package dev.pots.mobile.ui

import dev.pots.mobile.domain.error.BackendException
import kotlin.test.Test
import kotlin.test.assertEquals

class FailureTest {
    @Test
    fun everyBackendErrorHasSomethingToSay() {
        assertEquals(Failure.Offline, BackendException.Unreachable().toFailure())
        assertEquals(Failure.Unavailable, BackendException.Unavailable("busy").toFailure())
        assertEquals(
            Failure.Refused("Goal must be positive"),
            BackendException.Rejected("Goal must be positive").toFailure(),
        )
        assertEquals(
            Failure.Refused("Over the limit"),
            BackendException.IsaAllowanceExceeded("Over the limit").toFailure(),
        )
        assertEquals(Failure.Unexpected, BackendException.NotFound("gone").toFailure())
        assertEquals(Failure.Unexpected, BackendException.Unexpected("broken").toFailure())
    }
}
