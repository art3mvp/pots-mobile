package dev.pots.mobile.data.remote

import kotlinx.serialization.Serializable

/** Money on the wire: decimal text in major units plus an ISO 4217 code, never a JSON number. */
@Serializable
internal data class MoneyDto(
    val amount: String,
    val currency: String,
)

@Serializable
internal data class OpenAccountRequestDto(
    val customerId: String,
    val type: String,
    val currency: String,
)

@Serializable
internal data class AccountDto(
    val id: String,
    val customerId: String,
    val type: String,
    val currency: String,
)

@Serializable
internal data class CreatePotRequestDto(
    val name: String,
    val goal: MoneyDto,
    val style: String,
)

@Serializable
internal data class PotDto(
    val id: String,
    val accountId: String,
    val name: String,
    val goal: MoneyDto,
    val style: String,
)

@Serializable
internal data class DepositRequestDto(
    val amount: MoneyDto,
)

@Serializable
internal data class DepositDto(
    val id: String,
    val accountId: String,
    val potId: String,
    val amount: MoneyDto,
    val taxYear: String,
    val status: String,
)

@Serializable
internal data class PaymentDto(
    val depositId: String,
    val status: String,
    val consentId: String? = null,
)

@Serializable
internal data class BalanceDto(
    val potId: String,
    val amount: String,
    val currency: String,
)

@Serializable
internal data class OrderRequestDto(
    val potId: String,
    val isin: String,
    val side: String,
    val quantity: String,
)

@Serializable
internal data class OrderDto(
    val id: String,
    val potId: String,
    val isin: String,
    val side: String,
    val quantity: String,
    val dealingDate: String,
    val status: String,
)

@Serializable
internal data class HoldingDto(
    val isin: String,
    val quantity: String,
    val lastPrice: String,
    val value: MoneyDto,
)

@Serializable
internal data class PortfolioDto(
    val potId: String,
    val cash: List<MoneyDto> = emptyList(),
    val holdings: List<HoldingDto> = emptyList(),
)

/** The error body of the backend (RFC 9457 problem details). */
@Serializable
internal data class IsaAllowanceDto(
    val taxYear: String,
    val limit: MoneyDto,
    val used: MoneyDto,
    val remaining: MoneyDto,
)

@Serializable
internal data class InstrumentDto(
    val isin: String,
    val name: String,
    val indicativePrice: MoneyDto,
)

@Serializable
internal data class ProblemDto(
    val type: String? = null,
    val title: String? = null,
    val status: Int? = null,
    val detail: String? = null,
)
