package dev.pots.mobile.data.repository

import dev.pots.mobile.data.remote.AccountDto
import dev.pots.mobile.data.remote.CreatePotRequestDto
import dev.pots.mobile.data.remote.IsaAllowanceDto
import dev.pots.mobile.data.remote.OpenAccountRequestDto
import dev.pots.mobile.data.remote.PotDto
import dev.pots.mobile.data.remote.backendCall
import dev.pots.mobile.data.remote.idempotencyKey
import dev.pots.mobile.data.remote.toDomain
import dev.pots.mobile.data.remote.toDto
import dev.pots.mobile.domain.model.Account
import dev.pots.mobile.domain.model.AccountId
import dev.pots.mobile.domain.model.AccountType
import dev.pots.mobile.domain.model.CustomerId
import dev.pots.mobile.domain.model.IdempotencyKey
import dev.pots.mobile.domain.model.InvestmentStyle
import dev.pots.mobile.domain.model.IsaAllowance
import dev.pots.mobile.domain.model.Pot
import dev.pots.mobile.domain.money.Money
import dev.pots.mobile.domain.repository.AccountRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody

/** [AccountRepository] backed by the account service's REST API. */
class KtorAccountRepository(
    private val client: HttpClient,
) : AccountRepository {
    override suspend fun openAccount(
        customerId: CustomerId,
        type: AccountType,
        currency: String,
        key: IdempotencyKey,
    ): Account =
        backendCall {
            client
                .post("v1/accounts") {
                    idempotencyKey(key)
                    setBody(OpenAccountRequestDto(customerId.value, type.name, currency))
                }.body<AccountDto>()
                .toDomain()
        }

    override suspend fun account(id: AccountId): Account =
        backendCall {
            client.get("v1/accounts/${id.value}").body<AccountDto>().toDomain()
        }

    override suspend fun accounts(customerId: CustomerId): List<Account> =
        backendCall {
            client
                .get("v1/accounts") { parameter("customerId", customerId.value) }
                .body<List<AccountDto>>()
                .map { it.toDomain() }
        }

    override suspend fun isaAllowance(accountId: AccountId): IsaAllowance =
        backendCall {
            client.get("v1/accounts/${accountId.value}/isa-allowance").body<IsaAllowanceDto>().toDomain()
        }

    override suspend fun createPot(
        accountId: AccountId,
        name: String,
        goal: Money,
        style: InvestmentStyle,
        key: IdempotencyKey,
    ): Pot =
        backendCall {
            client
                .post("v1/accounts/${accountId.value}/pots") {
                    idempotencyKey(key)
                    setBody(CreatePotRequestDto(name, goal.toDto(), style.name))
                }.body<PotDto>()
                .toDomain()
        }

    override suspend fun pots(accountId: AccountId): List<Pot> =
        backendCall {
            client.get("v1/accounts/${accountId.value}/pots").body<List<PotDto>>().map { it.toDomain() }
        }
}
