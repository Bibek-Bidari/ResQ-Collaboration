package com.example.resq.model

data class SuperAdminInviteModel(
    var id: String = "",
    val fullName: String = "",
    val emailAddress: String = "",
    val assignedStation: String = "Lalitpur District Police Office",
    val jurisdiction: String = "",
    val invitationCode: String = "",
    val invitationLink: String = "",
    val status: String = "Pending",
    val createdAt: Long = System.currentTimeMillis()
)
