package com.example.resq.model

data class SupervisorRegistrationModel(
    var uid: String = "",
    val officialEmail: String = "",
    val invitationCode: String = "",
    val fullName: String = "",
    val phoneNumber: String = "",
    val designation: String = "Senior Supervisor",
    val department: String = "Kathmandu Metropolitan HQ",
    val password: String = "",
    val agreedToTerms: Boolean = true,
    val role: String = "Supervisor",
    val isVerified: Boolean = true
)
