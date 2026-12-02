package dev.pots.mobile.android

import android.app.Application
import dev.pots.mobile.di.initKoin
import org.koin.android.ext.koin.androidContext

/** Sets up dependency injection before any screen exists. */
class PotsApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin { androidContext(this@PotsApplication) }
    }
}
