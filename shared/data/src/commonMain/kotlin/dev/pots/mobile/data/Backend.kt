package dev.pots.mobile.data

import dev.pots.mobile.data.remote.createBackendClient
import dev.pots.mobile.data.repository.KtorAccountRepository
import dev.pots.mobile.data.repository.KtorBankSandbox
import dev.pots.mobile.data.repository.KtorDepositRepository
import dev.pots.mobile.data.repository.KtorInstrumentRepository
import dev.pots.mobile.data.repository.KtorOrderRepository
import dev.pots.mobile.data.repository.KtorPortfolioRepository
import dev.pots.mobile.domain.repository.AccountRepository
import dev.pots.mobile.domain.repository.BankSandbox
import dev.pots.mobile.domain.repository.DepositRepository
import dev.pots.mobile.domain.repository.InstrumentRepository
import dev.pots.mobile.domain.repository.OrderRepository
import dev.pots.mobile.domain.repository.PortfolioRepository

/**
 * Everything the app can ask of one backend. The repositories share a single HTTP client, and
 * nothing about HTTP leaves this module: callers only see the domain's interfaces.
 *
 * @param baseUrl the base URL of the backend's gateway, without a trailing slash. It is asked
 * before every request, so it may change while the app runs.
 */
class Backend(
    baseUrl: suspend () -> String,
) {
    private val client = createBackendClient(baseUrl)

    val accounts: AccountRepository = KtorAccountRepository(client)
    val deposits: DepositRepository = KtorDepositRepository(client)
    val bank: BankSandbox = KtorBankSandbox(client)
    val orders: OrderRepository = KtorOrderRepository(client)
    val portfolios: PortfolioRepository = KtorPortfolioRepository(client)
    val instruments: InstrumentRepository = KtorInstrumentRepository(client)
}
