package com.lenolium.kidfinanceapp.data.model

data class BoxesResponse(
    val message: String,
    val boxes: List<BoxDto>
)

data class BoxDto(
    val id: Int,
    val childId: Int,
    val title: String,
    val boxType: String,
    val targetAmount: Double?,
    val currentAmount: Double,
    val isCompleted: Boolean,
    val progressPercent: Double?,
    val createdAt: String
)