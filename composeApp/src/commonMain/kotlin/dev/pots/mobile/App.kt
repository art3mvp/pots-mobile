package dev.pots.mobile

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.pots.mobile.designsystem.theme.PotsTheme
import dev.pots.mobile.domain.model.ThemeChoice
import dev.pots.mobile.navigation.PotsNavHost
import dev.pots.mobile.navigation.WelcomeNavHost
import dev.pots.mobile.session.AppViewModel
import dev.pots.mobile.session.SessionState
import dev.pots.mobile.ui.testTagsAsIds
import org.koin.compose.viewmodel.koinViewModel

/**
 * Root of the user interface shared by Android and iOS. It shows the welcome screen until an
 * account has been opened on this device, and the account's screens from then on.
 */
@Composable
fun App(viewModel: AppViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val theme by viewModel.theme.collectAsStateWithLifecycle()
    val darkTheme =
        when (theme) {
            ThemeChoice.SYSTEM -> isSystemInDarkTheme()
            ThemeChoice.LIGHT -> false
            ThemeChoice.DARK -> true
        }
    PotsTheme(darkTheme = darkTheme) {
        Surface(modifier = Modifier.fillMaxSize().testTagsAsIds(), color = MaterialTheme.colorScheme.background) {
            when (state) {
                // Reading the session takes a few milliseconds: an empty background avoids a flash.
                SessionState.Loading -> Box(Modifier.fillMaxSize())
                SessionState.SignedOut -> WelcomeNavHost()
                is SessionState.Active -> PotsNavHost()
            }
        }
    }
}
