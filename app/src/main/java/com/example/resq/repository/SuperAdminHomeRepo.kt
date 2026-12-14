package com.example.resq.repository

import com.example.resq.model.SuperAdminHomeModel

interface SuperAdminHomeRepo {
    fun getHomeOverview(
        adminNameHint: String? = null,
        callback: (Boolean, SuperAdminHomeModel, String) -> Unit
    )
}
