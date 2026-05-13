package com.lenolium.kidfinanceapp.data.model

data class RegisterParentResponse(
    val message: String,
    val parent: ParentDto
)

data class ParentDto(
    val id: Int,
    val name: String,
    val familyRole: String,
    val createdAt: String
)