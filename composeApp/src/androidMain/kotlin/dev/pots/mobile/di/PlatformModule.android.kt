package dev.pots.mobile.di

import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val platformModule: Module =
    module {
        single { StorageFile(androidContext().filesDir.resolve(STORAGE_FILE_NAME).absolutePath) }
    }
