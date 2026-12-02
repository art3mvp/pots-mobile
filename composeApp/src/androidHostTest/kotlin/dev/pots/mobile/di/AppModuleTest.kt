package dev.pots.mobile.di

import dev.pots.mobile.domain.BackendEnvironment
import dev.pots.mobile.feature.home.HomeViewModel
import dev.pots.mobile.feature.welcome.WelcomeViewModel
import dev.pots.mobile.session.AppViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertNotNull

/**
 * A missing or mistyped definition only fails when the screen that needs it opens. This test
 * builds every view model from the real modules, so such a mistake fails the build instead.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AppModuleTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun everyViewModelCanBeBuilt() {
        val platform = module { single { SessionFile(folder.newFile(SESSION_FILE_NAME).absolutePath) } }
        val koin =
            koinApplication {
                modules(platform, dataModule(BackendEnvironment("Test", "http://backend.test")), viewModelModule)
            }.koin

        assertNotNull(koin.get<AppViewModel>())
        assertNotNull(koin.get<WelcomeViewModel>())
        assertNotNull(koin.get<HomeViewModel>())
    }
}
