package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.SuperAdminSupervisorsModel
import com.example.resq.repository.SuperAdminSupervisorsRepo
import com.example.resq.repository.SuperAdminSupervisorsRepoImpl

class SuperAdminSupervisorsViewModel(
    private val repository: SuperAdminSupervisorsRepo = SuperAdminSupervisorsRepoImpl()
) : ViewModel() {

    fun getSupervisors(
        callback: (Boolean, SuperAdminSupervisorsModel, String) -> Unit
    ) {
        repository.getSupervisors(callback)
    }

    fun toggleSupervisorStatus(
        supervisorId: String,
        callback: (Boolean, String) -> Unit
    ) {
        repository.toggleSupervisorStatus(supervisorId, callback)
    }
}
