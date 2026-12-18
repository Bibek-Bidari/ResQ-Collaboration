package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.SupervisorRegistrationModel
import com.example.resq.repository.SupervisorRegistrationRepo
import com.example.resq.repository.SupervisorRegistrationRepoImpl

class SupervisorRegistrationViewModel(
    private val repository: SupervisorRegistrationRepo = SupervisorRegistrationRepoImpl()
) : ViewModel() {

    fun verifyInvitation(
        email: String,
        code: String,
        callback: (Boolean, String) -> Unit
    ) {
        repository.verifyInvitation(email, code, callback)
    }

    fun registerSupervisor(
        model: SupervisorRegistrationModel,
        callback: (Boolean, String) -> Unit
    ) {
        when {
            model.fullName.isBlank() || model.phoneNumber.isBlank() ||
                model.designation.isBlank() || model.department.isBlank() -> {
                callback(false, "Please complete all required details")
                return
            }
            model.password.length < 6 -> {
                callback(false, "Password must satisfy security rules")
                return
            }
            !model.agreedToTerms -> {
                callback(false, "Please accept Terms & Conditions")
                return
            }
            else -> repository.registerSupervisor(model, callback)
        }
    }
}
