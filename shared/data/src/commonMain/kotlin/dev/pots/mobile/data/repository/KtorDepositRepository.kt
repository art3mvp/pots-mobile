package dev.pots.mobile.data.repository

import dev.pots.mobile.data.remote.DepositDto
import dev.pots.mobile.data.remote.DepositRequestDto
import dev.pots.mobile.data.remote.PaymentDto
import dev.pots.mobile.data.remote.backendCall
import dev.pots.mobile.data.remote.idempotencyKey
import dev.pots.mobile.data.remote.toDomain
import dev.pots.mobile.data.remote.toDto
import dev.pots.mobile.domain.error.BackendException
import dev.pots.mobile.domain.model.Deposit
import dev.pots.mobile.domain.model.DepositId
import dev.pots.mobile.domain.model.IdempotencyKey
import dev.pots.mobile.domain.model.Payment
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.money.Money
import dev.pots.mobile.domain.repository.DepositRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody

/** [DepositRepository] backed by the account service (deposits) and the ledger service (payments). */
class KtorDepositRepository(
    private val client: HttpClient,
) : DepositRepository {
    override suspend fun requestDeposit(
        potId: PotId,
        amount: Money,
        key: IdempotencyKey,
    ): Deposit =
        backendCall {
            client
                .post("v1/pots/${potId.value}/deposits") {
                    idempotencyKey(key)
                    setBody(DepositRequestDto(amount.toDto()))
                }.body<DepositDto>()
                .toDomain()
        }

    override suspend fun deposit(
        potId: PotId,
        id: DepositId,
    ): Deposit =
        backendCall {
            client.get("v1/pots/${potId.value}/deposits/${id.value}").body<DepositDto>().toDomain()
        }

    override suspend fun deposits(potId: PotId): List<Deposit> =
        backendCall {
            client.get("v1/pots/${potId.value}/deposits").body<List<DepositDto>>().map { it.toDomain() }
        }

    /**
     * The ledger service learns about a deposit from an event, a moment after the deposit was
     * requested. Until then it answers 404, which here means "not yet", not an error.
     */
    override suspend fun payment(depositId: DepositId): Payment? =
        try {
            backendCall {
                client.get("v1/deposits/${depositId.value}/payment").body<PaymentDto>().toDomain()
            }
        } catch (_: BackendException.NotFound) {
            null
        }
}
