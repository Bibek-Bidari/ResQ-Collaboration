package com.example.resq.repository

import com.example.resq.model.SuperAdminSupervisorsModel

interface SuperAdminSupervisorsRepo {
    fun getSupervisors(
        callback: (Boolean, SuperAdminSupervisorsModel, String) -> Unit
    )

    fun toggleSupervisorStatus(
        supervisorId: String,
        callback: (Boolean, String) -> Unit
    )
}
