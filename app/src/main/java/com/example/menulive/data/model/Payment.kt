package com.example.menulive.data.model

import java.util.Date

data class Payment(
    val paymentId: String,
    val orderId: String,
    val method: String, // mobile money/card
    val amount: Double,
    val status: String,
    val transactionRef: String,
    val paidAt: Date = Date()
)
