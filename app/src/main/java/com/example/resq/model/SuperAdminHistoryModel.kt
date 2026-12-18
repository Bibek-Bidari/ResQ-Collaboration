package com.example.resq.model

data class SuperAdminHistoryItem(
    val id: String = "",
    val supervisorName: String = "",
    val email: String = "",
    val station: String = "",
    val eventType: String = "REGISTERED", // "REGISTERED", "INVITED", "ACTIVATED"
    val title: String = "",
    val timestamp: Long = 0L,
    val formattedDateTime: String = "",
    val isActive: Boolean = false
)

data class SuperAdminHistoryModel(
    val items: List<SuperAdminHistoryItem> = emptyList(),
    val totalCreatedCount: Int = 0,
    val totalInvitedCount: Int = 0
)
