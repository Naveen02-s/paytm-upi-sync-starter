package com.example.paytmupisync.data.repository

import com.example.paytmupisync.data.model.CreateTransactionRequest
import com.example.paytmupisync.data.model.ParsedPayment
import com.example.paytmupisync.data.model.SummaryResponse
import com.example.paytmupisync.data.model.TransactionDto
import com.example.paytmupisync.data.remote.ApiService
import com.example.paytmupisync.data.remote.SocketManager

class TransactionRepository(
    private val apiService: ApiService,
    private val socketManager: SocketManager,
) {
    suspend fun ingestPayment(payment: ParsedPayment): Result<Unit> = runCatching {
        apiService.createTransaction(
            CreateTransactionRequest(
                senderName = payment.senderName,
                amount = payment.amount,
                transactionId = payment.transactionId,
                receivedAt = payment.timestampIso,
                rawMessage = payment.rawMessage,
            ),
        )
    }.map { Unit }

    suspend fun getTransactions(range: String): Result<List<TransactionDto>> = runCatching {
        apiService.getTransactions(range).items
    }

    suspend fun getSummary(range: String): Result<SummaryResponse> = runCatching {
        apiService.getSummary(range)
    }

    fun connectSocket(
        token: String,
        onTransaction: (TransactionDto) -> Unit,
        onSummary: (SummaryResponse) -> Unit,
    ) {
        socketManager.connect(token, onTransaction, onSummary)
    }

    fun disconnectSocket() {
        socketManager.disconnect()
    }
}

