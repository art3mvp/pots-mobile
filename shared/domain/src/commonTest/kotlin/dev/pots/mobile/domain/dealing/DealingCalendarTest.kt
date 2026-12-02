package dev.pots.mobile.domain.dealing

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class DealingCalendarTest {
    @Test
    fun anOrderBeforeTheCutOffDealsTheSameDay() {
        // Wednesday 2 December 2026; London is on GMT, so 13:59 there is 13:59 UTC.
        assertEquals(LocalDate(2026, 12, 2), dealingDateAt("2026-12-02T13:59:59Z"))
    }

    @Test
    fun anOrderAtTheCutOffDealsTheNextDay() {
        assertEquals(LocalDate(2026, 12, 3), dealingDateAt("2026-12-02T14:00:00Z"))
    }

    @Test
    fun theCutOffFollowsBritishSummerTime() {
        // Wednesday 1 July 2026; London is an hour ahead of UTC, so the cut-off is at 13:00 UTC.
        assertEquals(LocalDate(2026, 7, 1), dealingDateAt("2026-07-01T12:59:59Z"))
        assertEquals(LocalDate(2026, 7, 2), dealingDateAt("2026-07-01T13:00:00Z"))
    }

    @Test
    fun anOrderOnFridayAfternoonDealsOnMonday() {
        assertEquals(LocalDate(2026, 12, 7), dealingDateAt("2026-12-04T15:00:00Z"))
    }

    @Test
    fun anOrderAtTheWeekendDealsOnMondayWhateverTheTime() {
        assertEquals(LocalDate(2026, 12, 7), dealingDateAt("2026-12-05T09:00:00Z"))
        assertEquals(LocalDate(2026, 12, 7), dealingDateAt("2026-12-06T09:00:00Z"))
    }

    @Test
    fun theDayIsTheOneInLondonNotTheOneInUtc() {
        // 23:30 UTC on Tuesday 30 June is already 00:30 on Wednesday in London.
        assertEquals(LocalDate(2026, 7, 1), dealingDateAt("2026-06-30T23:30:00Z"))
    }

    private fun dealingDateAt(instant: String): LocalDate = DealingCalendar.dealingDateFor(Instant.parse(instant))
}
