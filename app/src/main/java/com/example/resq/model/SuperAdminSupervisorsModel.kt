package com.example.resq.model

data class SuperAdminSupervisorsModel(
    val supervisors: List<SuperAdminSupervisorItem> = emptyList(),
    val activeCount: Int = 0,
    val inactiveCount: Int = 0
)
