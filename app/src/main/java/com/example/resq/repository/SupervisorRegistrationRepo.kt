package com.example.resq.repository

import com.example.resq.model.SupervisorRegistrationModel

interface SupervisorRegistrationRepo {
    fun verifyInvitation(
        email: String,
        code: String,
        callback: (Boolean, String) -> Unit
    )

    fun registerSupervisor(
        model: SupervisorRegistrationModel,
        callback: (Boolean, String) -> Unit
    )
}
