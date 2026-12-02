package dev.pots.mobile.di

import dev.pots.mobile.data.Backend
import dev.pots.mobile.data.DeviceStorage
import dev.pots.mobile.data.localBackendEnvironment
import dev.pots.mobile.domain.BackendEnvironment
import dev.pots.mobile.domain.model.PotId
import dev.pots.mobile.domain.repository.AccountRepository
import dev.pots.mobile.domain.repository.BankSandbox
import dev.pots.mobile.domain.repository.DepositRepository
import dev.pots.mobile.domain.repository.InstrumentRepository
import dev.pots.mobile.domain.repository.OrderRepository
import dev.pots.mobile.domain.repository.PortfolioRepository
import dev.pots.mobile.domain.repository.SessionRepository
import dev.pots.mobile.domain.repository.SettingsRepository
import dev.pots.mobile.feature.createpot.CreatePotViewModel
import dev.pots.mobile.feature.deposit.DepositViewModel
import dev.pots.mobile.feature.home.HomeViewModel
import dev.pots.mobile.feature.invest.InvestViewModel
import dev.pots.mobile.feature.potdetail.PotDetailViewModel
import dev.pots.mobile.feature.settings.SettingsViewModel
import dev.pots.mobile.feature.welcome.WelcomeViewModel
import dev.pots.mobile.session.AppViewModel
import kotlinx.coroutines.flow.first
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

/** What only a platform can provide: at the moment, the [StorageFile]. */
internal expect val platformModule: Module

/**
 * The backend the app talks to, what the device remembers, and the repositories on top of both.
 * This is the only place of the app that knows the data layer: everything else sees the domain's
 * interfaces.
 *
 * @param environment the backend used unless the settings name another one.
 */
fun dataModule(environment: BackendEnvironment = localBackendEnvironment()): Module =
    module {
        single { environment }
        single { DeviceStorage(get<StorageFile>().path) }
        single<SessionRepository> { get<DeviceStorage>().sessions }
        single<SettingsRepository> { get<DeviceStorage>().settings }
        single {
            val settings = get<SettingsRepository>()
            Backend(baseUrl = { settings.settings.first().backendUrl ?: environment.baseUrl })
        }
        single<AccountRepository> { get<Backend>().accounts }
        single<DepositRepository> { get<Backend>().deposits }
        single<BankSandbox> { get<Backend>().bank }
        single<OrderRepository> { get<Backend>().orders }
        single<PortfolioRepository> { get<Backend>().portfolios }
        single<InstrumentRepository> { get<Backend>().instruments }
    }

/** One view model per screen. */
val viewModelModule: Module =
    module {
        viewModel { AppViewModel(get(), get()) }
        viewModel { WelcomeViewModel(get(), get()) }
        viewModel { HomeViewModel(get(), get(), get()) }
        viewModel { CreatePotViewModel(get(), get()) }
        viewModel { (potId: PotId) -> PotDetailViewModel(potId, get(), get(), get(), get(), get(), get()) }
        viewModel { (potId: PotId) -> DepositViewModel(potId, get(), get(), get(), get()) }
        viewModel { (potId: PotId) -> InvestViewModel(potId, get(), get(), get()) }
        viewModel { SettingsViewModel(get(), get(), localBackendUrl = get<BackendEnvironment>().baseUrl) }
    }

/**
 * Starts dependency injection. Call it once, before the first screen is shown.
 *
 * @param platform extra set-up a platform needs, such as handing over the Android context.
 */
fun initKoin(platform: KoinAppDeclaration = {}): KoinApplication =
    startKoin {
        platform()
        modules(platformModule, dataModule(), viewModelModule)
    }
