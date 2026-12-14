package com.example.resq.repository

import com.example.resq.model.SuperAdminSettingsModel

interface SuperAdminSettingsRepo {
    fun getSettings(callback: (Boolean, SuperAdminSettingsModel, String) -> Unit)
    fun updateProfile(fullName: String, phone: String, callback: (Boolean, String) -> Unit)
    fun updatePassword(currentPassword: String, newPassword: String, callback: (Boolean, String) -> Unit)
    fun signOut(callback: (Boolean, String) -> Unit)
}
