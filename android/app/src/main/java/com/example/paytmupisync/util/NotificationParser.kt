package com.example.paytmupisync.util

import com.example.paytmupisync.data.model.ParsedPayment
import java.time.Instant
import java.util.Locale
import java.util.regex.Pattern

object NotificationParser {
    private val amountPattern = Pattern.compile("(?:Rs\\.?|INR|₹)\\s?([0-9]+(?:\\.[0-9]{1,2})?)")
    private val transactionIdPattern = Pattern.compile("(?:UPI Ref|Txn ID|Ref No|UTR)[:\\s#-]*([A-Za-z0-9]+)")
    private val senderPattern = Pattern.compile("(?:from|by|received from)\\s([A-Za-z0-9 ._-]+)", Pattern.CASE_INSENSITIVE)

    fun parse(rawTitle: String?, rawText: String?): ParsedPayment? {
        val message = listOfNotNull(rawTitle, rawText).joinToString(" ").trim()
        if (message.isBlank()) return null

        val normalized = message.lowercase(Locale.getDefault())
        val looksLikeCredit = normalized.contains("received") || normalized.contains("credited")
        if (!looksLikeCredit) return null

        val amountMatch = amountPattern.matcher(message)
        if (!amountMatch.find()) return null
        val amount = amountMatch.group(1)?.toDoubleOrNull() ?: return null

        val senderName = senderPattern.matcher(message).run {
            if (find()) group(1)?.trim().orEmpty() else "Unknown payer"
        }

        val transactionId = transactionIdPattern.matcher(message).run {
            if (find()) group(1)?.trim() else null
        }

        return ParsedPayment(
            senderName = senderName,
            amount = amount,
            transactionId = transactionId,
            timestampIso = Instant.now().toString(),
            rawMessage = message,
        )
    }
}

