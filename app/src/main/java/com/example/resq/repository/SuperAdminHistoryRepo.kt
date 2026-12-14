package com.example.resq.repository

import com.example.resq.model.SuperAdminHistoryModel

interface SuperAdminHistoryRepo {
    fun getHistory(callback: (Boolean, SuperAdminHistoryModel, String) -> Unit)
}
