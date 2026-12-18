package com.example.resq.repository

import com.example.resq.model.SuperAdminHistoryItem
import com.example.resq.model.SuperAdminHistoryModel
import com.google.android.gms.tasks.Tasks

class SuperAdminHistoryRepoImpl : SuperAdminHistoryRepo {
    private val database by lazy { getResqDatabase() }
    private val usersRef by lazy { database.getReference(NODE_RESQ_USERS) }
    private val invitesRef by lazy { database.getReference(NODE_SUPERVISOR_INVITES) }
    private val activitiesRef by lazy { database.getReference(NODE_SUPER_ADMIN_ACTIVITIES) }

    override fun getHistory(callback: (Boolean, SuperAdminHistoryModel, String) -> Unit) {
        val usersTask = usersRef.get()
        val invitesTask = invitesRef.get()
        val activitiesTask = activitiesRef.get()

        Tasks.whenAllComplete(usersTask, invitesTask, activitiesTask)
            .addOnSuccessListener {
                val items = mutableListOf<SuperAdminHistoryItem>()
                val seenKeys = mutableSetOf<String>()

                if (usersTask.isSuccessful) {
                    for (child in usersTask.result.children) {
                        val role = child.child("role").value?.toString()?.trim().orEmpty()
                        if (!role.equals("Supervisor", ignoreCase = true)) continue

                        val uid = child.key.orEmpty()
                        val fullName = child.child("fullName").value?.toString()?.trim()
                            ?.ifBlank { "Supervisor" } ?: "Supervisor"
                        val email = child.child("email").value?.toString()?.trim().orEmpty()
                        val station = child.child("station").value?.toString()?.trim().orEmpty()
                        val createdAt = child.child("createdAt").getValue(Long::class.java) ?: 0L
                        val lastLoginAt = child.child("lastLoginAt").getValue(Long::class.java) ?: 0L
                        val isActive = child.child("isActive").getValue(Boolean::class.java) ?: false

                        val regKey = "REGISTERED:${email.lowercase()}"
                        seenKeys.add(regKey)
                        items.add(
                            SuperAdminHistoryItem(
                                id = "REG-$uid",
                                supervisorName = fullName,
                                email = email,
                                station = station,
                                eventType = "REGISTERED",
                                title = "Supervisor Account Created",
                                timestamp = createdAt,
                                formattedDateTime = formatResqDateTime(createdAt),
                                isActive = isActive
                            )
                        )

                        if (lastLoginAt > 0L) {
                            val actKey = "ACTIVATED:${email.lowercase()}"
                            seenKeys.add(actKey)
                            items.add(
                                SuperAdminHistoryItem(
                                    id = "ACTV-$uid",
                                    supervisorName = fullName,
                                    email = email,
                                    station = station,
                                    eventType = "ACTIVATED",
                                    title = "Supervisor Activated (Logged In)",
                                    timestamp = lastLoginAt,
                                    formattedDateTime = formatResqDateTime(lastLoginAt),
                                    isActive = isActive
                                )
                            )
                        }
                    }
                }

                if (invitesTask.isSuccessful) {
                    for (child in invitesTask.result.children) {
                        val id = child.key.orEmpty()
                        val fullName = child.child("fullName").value?.toString()?.trim().orEmpty()
                        val email = child.child("emailAddress").value?.toString()?.trim().orEmpty()
                        val station = child.child("assignedStation").value?.toString()?.trim().orEmpty()
                        val code = child.child("invitationCode").value?.toString()?.trim().orEmpty()
                        val createdAt = child.child("createdAt").getValue(Long::class.java) ?: 0L

                        val invKey = "INVITED:${email.lowercase()}:$code"
                        seenKeys.add(invKey)
                        items.add(
                            SuperAdminHistoryItem(
                                id = "INV-$id",
                                supervisorName = fullName.ifBlank { email.ifBlank { "Invited Supervisor" } },
                                email = email,
                                station = if (code.isNotBlank()) "$station · $code" else station,
                                eventType = "INVITED",
                                title = "Invitation Sent",
                                timestamp = createdAt,
                                formattedDateTime = formatResqDateTime(createdAt),
                                isActive = false
                            )
                        )
                    }
                }

                if (activitiesTask.isSuccessful) {
                    for (child in activitiesTask.result.children) {
                        val id = child.key.orEmpty()
                        val category = child.child("category").value?.toString()?.trim()?.uppercase().orEmpty()
                        val email = child.child("email").value?.toString()?.trim().orEmpty()
                        val code = child.child("invitationCode").value?.toString()?.trim().orEmpty()
                        val dedupKey = when (category) {
                            "INVITED" -> "INVITED:${email.lowercase()}:$code"
                            else -> "$category:${email.lowercase()}"
                        }
                        if (email.isNotBlank() && dedupKey in seenKeys) continue

                        val title = child.child("title").value?.toString()?.trim().orEmpty()
                        if (title.isBlank()) continue
                        val name = child.child("supervisorName").value?.toString()?.trim().orEmpty()
                        val station = child.child("station").value?.toString()?.trim().orEmpty()
                        val ts = child.child("timestamp").getValue(Long::class.java) ?: 0L

                        items.add(
                            SuperAdminHistoryItem(
                                id = "LOG-$id",
                                supervisorName = name.ifBlank { email.ifBlank { title } },
                                email = email,
                                station = station,
                                eventType = category.ifBlank { "REGISTERED" },
                                title = title,
                                timestamp = ts,
                                formattedDateTime = formatResqDateTime(ts),
                                isActive = category == "ACTIVATED"
                            )
                        )
                    }
                }

                val sorted = items.sortedByDescending { it.timestamp }
                callback(
                    true,
                    SuperAdminHistoryModel(
                        items = sorted,
                        totalCreatedCount = sorted.count { it.eventType == "REGISTERED" },
                        totalInvitedCount = sorted.count { it.eventType == "INVITED" }
                    ),
                    "History synced"
                )
            }
            .addOnFailureListener { err ->
                callback(
                    false,
                    SuperAdminHistoryModel(),
                    mapFirebaseDatabaseError(err, "Unable to load supervisor history")
                )
            }
    }
}
