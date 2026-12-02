package dev.pots.mobile.data.repository

import dev.pots.mobile.data.remote.BalanceDto
import dev.pots.mobile.data.remote.PortfolioDto
import dev.pots.mobile.data.remote.backendCall
import dev.pots.mobile.data.remote.toDomain
import dev.pots.mobile.domain.model.Portfolio
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.money.Money
import dev.pots.mobile.domain.repository.PortfolioRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

/** [PortfolioRepository] backed by the portfolio service (read model) and the ledger service (balance). */
class KtorPortfolioRepository(
    private val client: HttpClient,
) : PortfolioRepository {
    override suspend fun portfolio(potId: PotId): Portfolio =
        backendCall {
            client.get("v1/pots/${potId.value}/portfolio").body<PortfolioDto>().toDomain()
        }

    override suspend fun cashBalance(
        potId: PotId,
        currency: String,
    ): Money =
        backendCall {
            client
                .get("v1/pots/${potId.value}/cash-balance") { parameter("currency", currency) }
                .body<BalanceDto>()
                .toDomain()
        }
}
