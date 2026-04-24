package com.example.paytmupisync

import android.app.Application
import com.example.paytmupisync.di.AppContainer

class PaytmUpiSyncApp : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}

