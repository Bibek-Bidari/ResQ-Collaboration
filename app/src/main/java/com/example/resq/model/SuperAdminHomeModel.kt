package com.example.resq.model

data class SuperAdminHomeModel(
    val adminName: String = "Rajendra Karki",
    val commandTitle: String = "Central Command Nepal",
    val totalSupervisors: Int = 24,
    val activeSupervisors: Int = 19,
    val pendingInvitations: Int = 5,
    val totalPoliceOfficers: Int = 186,
    val recentActivities: List<SuperAdminActivityItem> = emptyList()
)
