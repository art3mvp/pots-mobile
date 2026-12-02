package dev.pots.mobile.ui

import androidx.compose.runtime.Composable
import dev.pots.mobile.domain.model.AccountType
import dev.pots.mobile.domain.model.InvestmentStyle
import dev.pots.mobile.resources.Res
import dev.pots.mobile.resources.account_type_gia
import dev.pots.mobile.resources.account_type_isa
import dev.pots.mobile.resources.failure_offline
import dev.pots.mobile.resources.failure_unavailable
import dev.pots.mobile.resources.failure_unexpected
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
