package com.example.paytmupisync.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.paytmupisync.data.local.SessionManager
import com.example.paytmupisync.data.repository.AuthRepository
import com.example.paytmupisync.data.repository.TransactionRepository

class DashboardViewModelFactory(
    private val authRepository: AuthRepository,
    private val transactionRepository: TransactionRepository,
    private val sessionManager: SessionManager,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(authRepository, transactionRepository, sessionManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

