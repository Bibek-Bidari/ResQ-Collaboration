package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.SuperAdminHistoryItem
import com.example.resq.model.SuperAdminHistoryModel
import com.example.resq.repository.SuperAdminHistoryRepo
import com.example.resq.repository.SuperAdminHistoryRepoImpl

class SuperAdminHistoryViewModel(
    private val repository: SuperAdminHistoryRepo = SuperAdminHistoryRepoImpl()
) : ViewModel() {

    fun getHistory(callback: (Boolean, SuperAdminHistoryModel, String) -> Unit) {
        repository.getHistory(callback)
    }

    fun filterHistory(
        items: List<SuperAdminHistoryItem>,
        eventFilter: String,
        fromMillis: Long?,
        toMillis: Long?
    ): List<SuperAdminHistoryItem> {
        return filterSuperAdminHistory(items, eventFilter, fromMillis, toMillis)
    }
}

internal fun filterSuperAdminHistory(
    items: List<SuperAdminHistoryItem>,
    eventFilter: String,
    fromMillis: Long?,
    toMillis: Long?
): List<SuperAdminHistoryItem> {
    return items.filter { item ->
        val matchesType = when (eventFilter) {
            "Account Created" -> item.eventType == "REGISTERED"
            "Invited" -> item.eventType == "INVITED"
            "Activated" -> item.eventType == "ACTIVATED"
            else -> true
        }
        val matchesFrom = fromMillis == null || item.timestamp >= fromMillis
        val matchesTo = toMillis == null || item.timestamp <= toMillis
        matchesType && matchesFrom && matchesTo
    }
}
