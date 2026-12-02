package dev.pots.mobile.domain.model

import kotlin.jvm.JvmInline
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/** Identifies the person using the app. Generated on the device while there is no sign-in. */
@JvmInline
value class CustomerId(
    val value: String,
) {
    companion object {
        /** A new random id, for a customer the backend has not seen before. */
        @OptIn(ExperimentalUuidApi::class)
        fun random(): CustomerId = CustomerId(Uuid.random().toString())
    }
}

@JvmInline
value class AccountId(
    val value: String,
)

@JvmInline
value class PotId(
    val value: String,
)

@JvmInline
value class DepositId(
    val value: String,
)

@JvmInline
value class OrderId(
    val value: String,
)

/**
 * A key the client attaches to a request that creates something. Sending the same key again
 * returns what was created the first time, so a retry after a timeout or a double tap never
 * creates a duplicate.
 */
@JvmInline
value class IdempotencyKey(
    val value: String,
) {
    companion object {
        /** A new random key. Create one per form, and reuse it for every retry of that form. */
        @OptIn(ExperimentalUuidApi::class)
        fun random(): IdempotencyKey = IdempotencyKey(Uuid.random().toString())
    }
}
