package com.example.resq.repository

import com.example.resq.model.NotificationsModel
import com.example.resq.model.ResqUiStateStore

class NotificationsRepoImpl : NotificationsRepo {
    override fun getNotifications(callback: (Boolean, NotificationsModel, String) -> Unit) {
        val list = ResqUiStateStore.notifications.toList()
        callback(
            true,
            NotificationsModel(
                notifications = list,
                unreadCount = list.count { it.isUnread },
                emergencyCount = list.count { it.isEmergency }
            ),
            "Notifications loaded"
        )
    }

    override fun markAsRead(notificationId: String, callback: (Boolean, String) -> Unit) {
        val list = ResqUiStateStore.notifications
        val idx = list.indexOfFirst { it.id == notificationId }
        if (idx >= 0 && list[idx].isUnread) {
            list[idx] = list[idx].copy(isUnread = false)
        }
        callback(true, "Marked as read")
    }

    override fun markAllAsRead(callback: (Boolean, String) -> Unit) {
        val list = ResqUiStateStore.notifications
        list.forEachIndexed { index, item ->
            if (item.isUnread) {
                list[index] = item.copy(isUnread = false)
            }
        }
        callback(true, "All notifications marked as read")
    }
}
