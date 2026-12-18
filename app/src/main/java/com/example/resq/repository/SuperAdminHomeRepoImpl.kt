package com.example.resq.repository

import com.example.resq.model.SuperAdminActivityItem
import com.example.resq.model.SuperAdminHomeModel
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth

class SuperAdminHomeRepoImpl : SuperAdminHomeRepo {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val database by lazy { getResqDatabase() }
    private val usersRef by lazy { database.getReference(NODE_RESQ_USERS) }
    private val invitesRef by lazy { database.getReference(NODE_SUPERVISOR_INVITES) }
    private val officersRef by lazy { database.getReference(NODE_POLICE_OFFICERS) }
    private val activitiesRef by lazy { database.getReference(NODE_SUPER_ADMIN_ACTIVITIES) }

    override fun getHomeOverview(
        adminNameHint: String?,
        callback: (Boolean, SuperAdminHomeModel, String) -> Unit
    ) {
        val fallbackName = adminNameHint?.takeIf { it.isNotBlank() } ?: "Rajendra Karki"
        val usersTask = usersRef.get()
        val invitesTask = invitesRef.get()
        val officersTask = officersRef.get()
        val activitiesTask = activitiesRef.get()

        Tasks.whenAllComplete(usersTask, invitesTask, officersTask, activitiesTask)
            .addOnSuccessListener {
                var resolvedAdminName = fallbackName
                var totalSupervisors = 0
                var activeSupervisors = 0
                val currentUid = auth.currentUser?.uid

                if (usersTask.isSuccessful) {
                    val usersSnap = usersTask.result
                    for (child in usersSnap.children) {
                        if (!currentUid.isNullOrBlank() && child.key == currentUid) {
                            val name = child.child("fullName").value?.toString()?.trim()
                            if (!name.isNullOrBlank()) resolvedAdminName = name
                        }
                        val role = child.child("role").value?.toString()?.trim().orEmpty()
                        if (role.equals("Supervisor", ignoreCase = true)) {
                            totalSupervisors++
                            val isActive = child.child("isActive").getValue(Boolean::class.java) ?: false
                            if (isActive) activeSupervisors++
                        }
                    }
                }

                var pendingInvitations = 0
                if (invitesTask.isSuccessful) {
                    val invitesSnap = invitesTask.result
                    for (child in invitesSnap.children) {
                        val status = child.child("status").value?.toString()?.trim().orEmpty()
                        if (status.isBlank() || status.equals("Pending", ignoreCase = true)) {
                            pendingInvitations++
                        }
                    }
                }

                val totalPoliceOfficers = if (officersTask.isSuccessful) {
                    officersTask.result.childrenCount.toInt()
                } else {
                    0
                }

                val activities = mutableListOf<Pair<Long, SuperAdminActivityItem>>()
                if (activitiesTask.isSuccessful) {
                    val actSnap = activitiesTask.result
                    val now = System.currentTimeMillis()
                    for (child in actSnap.children) {
                        val id = child.child("id").value?.toString()?.ifBlank { child.key.orEmpty() }
                            ?: child.key.orEmpty()
                        val title = child.child("title").value?.toString()?.trim().orEmpty()
                        if (title.isBlank()) continue
                        val subtitle = child.child("subtitle").value?.toString()?.trim().orEmpty()
                        val category = child.child("category").value?.toString()?.trim()
                            ?.ifBlank { "INVITED" } ?: "INVITED"
                        val timestamp = child.child("timestamp").getValue(Long::class.java) ?: 0L
                        activities.add(
                            timestamp to SuperAdminActivityItem(
                                id = id,
                                title = title,
                                subtitle = subtitle,
                                timeAgo = formatResqRelativeTime(timestamp, now),
                                category = category
                            )
                        )
                    }
                }

                val sortedActivities = activities
                    .sortedByDescending { it.first }
                    .map { it.second }

                callback(
                    true,
                    SuperAdminHomeModel(
                        adminName = resolvedAdminName,
                        commandTitle = "Central Command Nepal",
                        totalSupervisors = totalSupervisors,
                        activeSupervisors = activeSupervisors,
                        pendingInvitations = pendingInvitations,
                        totalPoliceOfficers = totalPoliceOfficers,
                        recentActivities = sortedActivities
                    ),
                    "Super Admin portal synced"
                )
            }
            .addOnFailureListener { err ->
                callback(
                    true,
                    SuperAdminHomeModel(
                        adminName = fallbackName,
                        commandTitle = "Central Command Nepal",
                        totalSupervisors = 0,
                        activeSupervisors = 0,
                        pendingInvitations = 0,
                        totalPoliceOfficers = 0,
                        recentActivities = emptyList()
                    ),
                    mapFirebaseDatabaseError(err, "Unable to sync portal data")
                )
            }
    }
}
