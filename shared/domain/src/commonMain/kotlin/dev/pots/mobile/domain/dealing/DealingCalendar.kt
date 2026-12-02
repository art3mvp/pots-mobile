package dev.pots.mobile.domain.dealing

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/**
 * When an order placed now would deal. Orders deal once per working day: one placed before 14:00
 * London time on a working day deals that day, any other on the next working day.
 *
 * The backend decides the real dealing date when it takes the order and sends it back. This is
 * the same rule on the device, so the form can say what to expect before the order is placed.
 * Like the backend, it knows weekends but not bank holidays.
 */
object DealingCalendar {
    /** The cut-off is a time on the clock in London, so it moves with British Summer Time. */
    val Zone: TimeZone = TimeZone.of("Europe/London")

    /** Orders placed at or after this time deal on the next working day. */
    val CutOff: LocalTime = LocalTime(hour = 14, minute = 0)

    /** The dealing date of an order placed at [placedAt]. */
    fun dealingDateFor(placedAt: Instant): LocalDate {
        val london = placedAt.toLocalDateTime(Zone)
        if (london.date.isWorkingDay && london.time < CutOff) return london.date
        var date = london.date
        do {
            date = date.plus(1, DateTimeUnit.DAY)
        } while (!date.isWorkingDay)
        return date
    }

    private val LocalDate.isWorkingDay: Boolean
        get() = dayOfWeek != DayOfWeek.SATURDAY && dayOfWeek != DayOfWeek.SUNDAY
}
