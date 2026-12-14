package com.example.resq.model

data class SuperAdminSettingsModel(
    val fullName: String = "Rajendra Karki",
    val adminId: String = "SA-001",
    val email: String = "rajendra.karki@resq.gov.np",
    val phone: String = "+977-9851100223",
    val criticalAlertsEnabled: Boolean = true,
    val inviteAuditAlertsEnabled: Boolean = true
)
