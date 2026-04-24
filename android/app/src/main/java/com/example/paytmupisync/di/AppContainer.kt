package com.example.paytmupisync.di

import android.content.Context
import com.example.paytmupisync.data.local.SessionManager
import com.example.paytmupisync.data.remote.ApiClient
import com.example.paytmupisync.data.remote.SocketManager
import com.example.paytmupisync.data.repository.AuthRepository
import com.example.paytmupisync.data.repository.TransactionRepository
import com.example.paytmupisync.util.NotificationHelper

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val sessionManager = SessionManager(appContext)
    private val apiClient = ApiClient(sessionManager)
    private val socketManager = SocketManager()
    val notificationHelper = NotificationHelper(appContext)

    val authRepository = AuthRepository(
        apiService = apiClient.apiService,
        sessionManager = sessionManager,
    )

    val transactionRepository = TransactionRepository(
        apiService = apiClient.apiService,
        socketManager = socketManager,
    )
}

