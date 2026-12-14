package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.SuperAdminSettingsModel
import com.example.resq.repository.SuperAdminSettingsRepo
import com.example.resq.repository.SuperAdminSettingsRepoImpl

class SuperAdminSettingsViewModel(
    private val repository: SuperAdminSettingsRepo = SuperAdminSettingsRepoImpl()
) : ViewModel() {

    fun getSettings(callback: (Boolean, SuperAdminSettingsModel, String) -> Unit) {
        repository.getSettings(callback)
    }

    fun updateProfile(fullName: String, phone: String, callback: (Boolean, String) -> Unit) {
        repository.updateProfile(fullName, phone, callback)
    }

    fun updatePassword(currentPassword: String, newPassword: String, callback: (Boolean, String) -> Unit) {
        repository.updatePassword(currentPassword, newPassword, callback)
    }

    fun signOut(callback: (Boolean, String) -> Unit) {
        repository.signOut(callback)
    }
}
