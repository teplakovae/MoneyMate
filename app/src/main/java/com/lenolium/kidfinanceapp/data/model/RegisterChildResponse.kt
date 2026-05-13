package com.lenolium.kidfinanceapp.data.model

data class RegisterChildResponse(
    val message: String,
    val child: ChildDto
)

data class ChildDto(
    val id: Int,
    val name: String,
    val age: Int,
    val avatarId: Int,
    val inviteCode: String,
    val createdAt: String
)