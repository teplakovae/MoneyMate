package com.lenolium.kidfinanceapp.data.model

data class ConnectChildRequest(
    val parentId: Int,
    val inviteCode: String
)