package com.example.paytmupisync.ui.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.paytmupisync.data.local.SessionManager
import com.example.paytmupisync.data.model.SummaryResponse
import com.example.paytmupisync.data.model.TransactionDto
import com.example.paytmupisync.data.repository.AuthRepository
import com.example.paytmupisync.data.repository.TransactionRepository
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val authRepository: AuthRepository,
    private val transactionRepository: TransactionRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {
    private val _transactions = MutableLiveData<List<TransactionDto>>(emptyList())
    val transactions: LiveData<List<TransactionDto>> = _transactions

    private val _summary = MutableLiveData<SummaryResponse?>()
    val summary: LiveData<SummaryResponse?> = _summary

    private val _events = MutableLiveData<DashboardEvent>()
    val events: LiveData<DashboardEvent> = _events

    private var selectedRange: String = "daily"

    fun loadInitialData() {
        refresh()

        sessionManager.getToken()?.let { token ->
            transactionRepository.connectSocket(
                token = token,
                onTransaction = { transaction ->
                    val updated = listOf(transaction) + _transactions.value.orEmpty().filter { it.id != transaction.id }
                    _transactions.postValue(updated)
                    _events.postValue(DashboardEvent.ShowTransactionAlert(transaction))
                },
                onSummary = { summary ->
                    _summary.postValue(summary)
                },
            )
        }
    }

    fun setRange(range: String) {
        selectedRange = range
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            transactionRepository.getTransactions(selectedRange)
                .onSuccess { _transactions.value = it }
                .onFailure { _events.value = DashboardEvent.ShowError(it.message ?: "Failed to load transactions") }

            transactionRepository.getSummary(selectedRange)
                .onSuccess { _summary.value = it }
                .onFailure { _events.value = DashboardEvent.ShowError(it.message ?: "Failed to load summary") }
        }
    }

    fun logout() {
        transactionRepository.disconnectSocket()
        authRepository.logout()
        _events.value = DashboardEvent.LoggedOut
    }

    override fun onCleared() {
        transactionRepository.disconnectSocket()
        super.onCleared()
    }
}

sealed interface DashboardEvent {
    data class ShowError(val message: String) : DashboardEvent
    data class ShowTransactionAlert(val transaction: TransactionDto) : DashboardEvent
    data object LoggedOut : DashboardEvent
}
