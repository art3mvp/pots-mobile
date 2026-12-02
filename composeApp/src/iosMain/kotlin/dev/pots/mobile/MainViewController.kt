package dev.pots.mobile

import androidx.compose.ui.window.ComposeUIViewController
import dev.pots.mobile.di.initKoin
import platform.UIKit.UIViewController

/** Started the first time it is read, so dependency injection is set up exactly once. */
private val koin by lazy { initKoin() }

/** Entry point called from Swift: hosts the shared user interface in a UIKit view controller. */
@Suppress("ktlint:standard:function-naming", "FunctionName")
fun MainViewController(): UIViewController {
    koin
    return ComposeUIViewController { App() }
}
