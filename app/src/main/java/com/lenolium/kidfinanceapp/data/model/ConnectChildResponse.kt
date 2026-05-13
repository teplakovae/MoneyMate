package com.lenolium.kidfinanceapp.data.model

data class ConnectChildResponse(
    val message: String,
    val child: ParentChildDto
)

data class ParentChildrenResponse(
    val message: String,
    val children: List<ParentChildDto>
)

data class ParentChildDto(
    val id: Int,
    val name: String,
    val age: Int,
    val inviteCode: String,
    val avatarId: Int?,
    val createdAt: String
)