package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.SuperAdminInviteModel
import com.example.resq.repository.SuperAdminInviteRepo
import com.example.resq.repository.SuperAdminInviteRepoImpl

class SuperAdminInviteViewModel(
    private val repository: SuperAdminInviteRepo = SuperAdminInviteRepoImpl()
) : ViewModel() {

    fun generateInvitation(
        fullName: String,
        email: String,
        station: String,
        jurisdiction: String,
        callback: (Boolean, SuperAdminInviteModel?, String) -> Unit
    ) {
        repository.generateInvitation(fullName, email, station, jurisdiction, callback)
    }
}
