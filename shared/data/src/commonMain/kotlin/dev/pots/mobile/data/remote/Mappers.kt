package dev.pots.mobile.data.remote

import dev.pots.mobile.domain.error.BackendException
import dev.pots.mobile.domain.model.Account
import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.CustomerId
import dev.pots.mobile.domain.model.Deposit
import dev.pots.mobile.domain.model.DepositId
import dev.pots.mobile.domain.model.Holding
import dev.pots.mobile.domain.model.Instrument
import dev.pots.mobile.domain.model.IsaAllowance
import dev.pots.mobile.domain.model.Order
import dev.pots.mobile.domain.model.OrderId
import dev.pots.mobile.domain.model.Payment
import dev.pots.mobile.domain.model.Portfolio
import dev.pots.mobile.domain.model.Pot
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.money.Decimal
import dev.pots.mobile.domain.money.Money
import kotlinx.datetime.LocalDate

internal fun Money.toDto(): MoneyDto = MoneyDto(amount = toDecimalString(), currency = currency)

internal fun MoneyDto.toDomain(): Money = understood { Money.parse(amount, currency) }

internal fun AccountDto.toDomain(): Account =
    Account(
        id = AccountId(id),
        customerId = CustomerId(customerId),
        type = enumOf(type),
        currency = currency,
    )

internal fun PotDto.toDomain(): Pot =
    Pot(
        id = PotId(id),
        accountId = AccountId(accountId),
        name = name,
        goal = goal.toDomain(),
        style = enumOf(style),
    )

internal fun DepositDto.toDomain(): Deposit =
    Deposit(
        id = DepositId(id),
        accountId = AccountId(accountId),
        potId = PotId(potId),
        amount = amount.toDomain(),
        taxYear = taxYear,
        status = enumOf(status),
    )

internal fun PaymentDto.toDomain(): Payment =
    Payment(
        depositId = DepositId(depositId),
        status = enumOf(status),
        consentId = consentId,
    )

internal fun BalanceDto.toDomain(): Money = understood { Money.parse(amount, currency) }

internal fun OrderDto.toDomain(): Order =
    Order(
        id = OrderId(id),
        potId = PotId(potId),
        isin = isin,
        side = enumOf(side),
        quantity = understood { Decimal.parse(quantity) },
        dealingDate = understood { LocalDate.parse(dealingDate) },
        status = enumOf(status),
    )

internal fun IsaAllowanceDto.toDomain(): IsaAllowance =
    IsaAllowance(
        taxYear = taxYear,
        limit = limit.toDomain(),
        used = used.toDomain(),
        remaining = remaining.toDomain(),
    )

internal fun InstrumentDto.toDomain(): Instrument =
    Instrument(isin = isin, name = name, indicativePrice = indicativePrice.toDomain())

internal fun PortfolioDto.toDomain(): Portfolio =
    Portfolio(
        potId = PotId(potId),
        cash = cash.map { it.toDomain() },
        holdings =
            holdings.map {
                Holding(
                    isin = it.isin,
                    quantity = understood { Decimal.parse(it.quantity) },
                    lastPrice = understood { Decimal.parse(it.lastPrice) },
                    value = it.value.toDomain(),
                )
            },
    )

/** Reads an enum constant by name; a name this version of the app does not know is an unexpected answer. */
private inline fun <reified T : Enum<T>> enumOf(name: String): T =
    enumValues<T>().firstOrNull { it.name == name }
        ?: throw BackendException.Unexpected("Unknown ${T::class.simpleName}: $name")

/** Runs a conversion of backend text; a value that cannot be read is an unexpected answer. */
private inline fun <T> understood(convert: () -> T): T =
    try {
        convert()
    } catch (e: IllegalArgumentException) {
        throw BackendException.Unexpected(e.message ?: "Unreadable value in the backend's answer", e)
    }
