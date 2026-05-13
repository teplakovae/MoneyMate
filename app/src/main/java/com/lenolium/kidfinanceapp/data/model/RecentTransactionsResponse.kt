package com.lenolium.kidfinanceapp.data.model

data class RecentTransactionsResponse(
    val message: String,
    val transactions: List<RecentTransactionDto>
)

data class RecentTransactionDto(
    val id: Int,
    val childId: Int,
    val boxId: Int?,
    val transactionType: String,
    val category: String,
    val amount: Double,
    val comment: String?,
    val operationDate: String,
    val createdAt: String,
    val boxTitle: String?,
    val boxType: String?
)