package com.example.resq.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resq.model.SuperAdminHomeModel
import com.example.resq.repository.SuperAdminHomeRepo
import com.example.resq.repository.SuperAdminHomeRepoImpl

class SuperAdminHomeViewModel(
    private val repository: SuperAdminHomeRepo = SuperAdminHomeRepoImpl()
) : ViewModel() {

    fun getHomeOverview(
        adminNameHint: String? = null,
        callback: (Boolean, SuperAdminHomeModel, String) -> Unit
    ) {
        repository.getHomeOverview(adminNameHint, callback)
    }
}
