package com.example.resq.repository

import com.example.resq.model.NotificationsModel

interface NotificationsRepo {
    fun getNotifications(callback: (Boolean, NotificationsModel, String) -> Unit)
    fun markAsRead(notificationId: String, callback: (Boolean, String) -> Unit)
    fun markAllAsRead(callback: (Boolean, String) -> Unit)
}
