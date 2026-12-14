package com.example.resq.repository

import com.example.resq.model.SuperAdminInviteModel

interface SuperAdminInviteRepo {
    fun generateInvitation(
        fullName: String,
        email: String,
        station: String,
        jurisdiction: String,
        callback: (Boolean, SuperAdminInviteModel?, String) -> Unit
    )
}
