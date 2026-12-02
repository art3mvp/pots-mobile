package dev.pots.mobile.ui

import androidx.compose.runtime.Composable
import dev.pots.mobile.domain.model.AccountType
import dev.pots.mobile.domain.model.DepositStatus
import dev.pots.mobile.domain.model.InvestmentStyle
import dev.pots.mobile.domain.model.OrderStatus
import dev.pots.mobile.resources.Res
import dev.pots.mobile.resources.account_type_gia
import dev.pots.mobile.resources.account_type_isa
import dev.pots.mobile.resources.deposit_status_failed
import dev.pots.mobile.resources.deposit_status_requested
import dev.pots.mobile.resources.deposit_status_settled
import dev.pots.mobile.resources.failure_offline
import dev.pots.mobile.resources.failure_unavailable
import dev.pots.mobile.resources.failure_unexpected
import dev.pots.mobile.resources.order_status_accepted
import dev.pots.mobile.resources.order_status_aggregated
import dev.pots.mobile.resources.order_status_filled
import dev.pots.mobile.resources.order_status_rejected
import dev.pots.mobile.resources.style_adventurous
import dev.pots.mobile.resources.style_balanced
import dev.pots.mobile.resources.style_cautious
import org.jetbrains.compose.resources.stringResource

/** The sentence shown to the user for a failure. */
@Composable
fun Failure.message(): String =
    when (this) {
        Failure.Offline -> stringResource(Res.string.failure_offline)
        Failure.Unavailable -> stringResource(Res.string.failure_unavailable)
        is Failure.Refused -> detail.ifBlank { stringResource(Res.string.failure_unexpected) }
        Failure.Unexpected -> stringResource(Res.string.failure_unexpected)
    }

/** The name of an account type as customers know it. */
@Composable
fun AccountType.label(): String =
    when (this) {
        AccountType.ISA -> stringResource(Res.string.account_type_isa)
        AccountType.GIA -> stringResource(Res.string.account_type_gia)
    }

/** The name of an investment style. */
@Composable
fun InvestmentStyle.label(): String =
    when (this) {
        InvestmentStyle.CAUTIOUS -> stringResource(Res.string.style_cautious)
        InvestmentStyle.BALANCED -> stringResource(Res.string.style_balanced)
        InvestmentStyle.ADVENTUROUS -> stringResource(Res.string.style_adventurous)
    }

/** Where a deposit is, in the customer's words. */
@Composable
fun DepositStatus.label(): String =
    when (this) {
        DepositStatus.REQUESTED -> stringResource(Res.string.deposit_status_requested)
        DepositStatus.SETTLED -> stringResource(Res.string.deposit_status_settled)
        DepositStatus.FAILED -> stringResource(Res.string.deposit_status_failed)
    }

/** Where an order is, in the customer's words. */
@Composable
fun OrderStatus.label(): String =
    when (this) {
        OrderStatus.ACCEPTED -> stringResource(Res.string.order_status_accepted)
        OrderStatus.AGGREGATED -> stringResource(Res.string.order_status_aggregated)
        OrderStatus.FILLED -> stringResource(Res.string.order_status_filled)
        OrderStatus.REJECTED -> stringResource(Res.string.order_status_rejected)
    }
