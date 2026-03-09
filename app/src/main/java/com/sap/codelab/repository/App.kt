package com.sap.codelab.repository

import android.app.Application
import com.sap.codelab.di.appModule
import com.sap.codelab.service.NotificationHelper
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/**
 * Extension of the Android Application class.
 */
internal class App : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@App)
            modules(appModule)
        }
        NotificationHelper.createChannels(this)
    }
}
