package dev.pots.mobile.domain.model

import dev.pots.mobile.domain.money.Decimal
import kotlinx.datetime.LocalDate

enum class OrderSide {
    BUY,
    SELL,
}

/** Where an order is in its life. [FILLED] and [REJECTED] are final. */
enum class OrderStatus {
    /** Taken; waiting for its dealing window to close. */
    ACCEPTED,

    /** Added up with other customers' orders and sent to the broker. */
    AGGREGATED,

    /** Executed. */
    FILLED,

    /** Not executed. */
    REJECTED,
    ;

    val isFinal: Boolean get() = this == FILLED || this == REJECTED
}

/**
 * An instruction to buy or sell units of one instrument for a pot.
 *
 * @property isin identifier of the instrument.
 * @property quantity number of units.
 * @property dealingDate the day the order is executed: orders deal once per working day.
 */
data class Order(
    val id: OrderId,
    val potId: PotId,
    val isin: String,
    val side: OrderSide,
    val quantity: Decimal,
    val dealingDate: LocalDate,
    val status: OrderStatus,
)
