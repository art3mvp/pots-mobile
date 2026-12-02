package dev.pots.mobile.navigation

import kotlinx.serialization.Serializable

/** The pots of the account. Start of the app once an account exists. */
@Serializable
data object HomeRoute

/** The form that creates a pot. */
@Serializable
data object CreatePotRoute

/** One pot: its value, what it holds and what can be done with it. */
@Serializable
data class PotDetailRoute(
    val potId: String,
)

/** Paying money into a pot. */
@Serializable
data class DepositRoute(
    val potId: String,
)

/** Buying or selling for a pot. */
@Serializable
data class InvestRoute(
    val potId: String,
)
