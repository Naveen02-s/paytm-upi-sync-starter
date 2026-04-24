package com.example.paytmupisync.data.model

data class TransactionDto(
    val id: String,
    val senderName: String,
    val amount: Double,
    val transactionId: String?,
    val provider: String,
    val source: String,
    val receivedAt: String,
    val createdAt: String,
)

data class CreateTransactionRequest(
    val senderName: String,
    val amount: Double,
    val transactionId: String?,
    val provider: String = "paytm",
    val source: String = "notification",
    val receivedAt: String,
    val rawMessage: String,
    val metadata: Map<String, String> = emptyMap(),
)

data class CreateTransactionResponse(
    val duplicate: Boolean,
    val transaction: TransactionDto?,
)

data class TransactionsResponse(
    val range: String,
    val items: List<TransactionDto>,
)

data class SummaryResponse(
    val range: String,
    val totalCount: Int,
    val totalAmount: Double,
    val startDate: String,
)

data class ParsedPayment(
    val senderName: String,
    val amount: Double,
    val transactionId: String?,
    val timestampIso: String,
    val rawMessage: String,
)

