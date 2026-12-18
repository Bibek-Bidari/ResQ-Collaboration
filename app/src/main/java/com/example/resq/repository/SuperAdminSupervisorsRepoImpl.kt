package com.example.resq.repository

import com.example.resq.model.SuperAdminSupervisorItem
import com.example.resq.model.SuperAdminSupervisorsModel

class SuperAdminSupervisorsRepoImpl : SuperAdminSupervisorsRepo {
    private val usersRef by lazy { getResqDatabase().getReference(NODE_RESQ_USERS) }

    override fun getSupervisors(callback: (Boolean, SuperAdminSupervisorsModel, String) -> Unit) {
        usersRef.get()
            .addOnSuccessListener { snapshot ->
                val listWithTime = mutableListOf<Pair<Long, SuperAdminSupervisorItem>>()
                for (child in snapshot.children) {
                    val role = child.child("role").value?.toString()?.trim().orEmpty()
                    if (!role.equals("Supervisor", ignoreCase = true)) continue

                    val uid = child.key.orEmpty()
                    if (uid.isBlank()) continue
                    val fullName = child.child("fullName").value?.toString()?.trim()
                        ?.ifBlank { "Supervisor" } ?: "Supervisor"
                    val parts = fullName.split(" ").filter { it.isNotBlank() }
                    val initials = parts.take(2).joinToString("") { it.first().uppercaseChar().toString() }
                        .ifBlank { "SU" }
                    val supervisorCode = child.child("supervisorCode").value?.toString()?.trim()
                        ?.ifBlank { "SUP-${uid.take(4).uppercase()}" } ?: "SUP-${uid.take(4).uppercase()}"
                    val email = child.child("email").value?.toString()?.trim().orEmpty()
                    val station = child.child("station").value?.toString()?.trim()
                        ?.ifBlank { "Kathmandu Metropolitan HQ" } ?: "Kathmandu Metropolitan HQ"
                    val phone = child.child("phoneNumber").value?.toString()?.trim().orEmpty()
                    val isActive = child.child("isActive").getValue(Boolean::class.java) ?: false
                    val createdAt = child.child("createdAt").getValue(Long::class.java) ?: 0L

                    listWithTime.add(
                        createdAt to SuperAdminSupervisorItem(
                            id = uid,
                            initials = initials,
                            fullName = fullName,
                            supervisorCode = supervisorCode,
                            email = email,
                            station = station,
                            jurisdiction = station,
                            phone = phone,
                            isActive = isActive
                        )
                    )
                }

                val sorted = listWithTime.sortedByDescending { it.first }.map { it.second }
                callback(
                    true,
                    SuperAdminSupervisorsModel(
                        supervisors = sorted,
                        activeCount = sorted.count { it.isActive },
                        inactiveCount = sorted.count { !it.isActive }
                    ),
                    "Supervisors synced"
                )
            }
            .addOnFailureListener { err ->
                callback(
                    false,
                    SuperAdminSupervisorsModel(),
                    mapFirebaseDatabaseError(err, "Unable to load supervisors")
                )
            }
    }

    override fun toggleSupervisorStatus(supervisorId: String, callback: (Boolean, String) -> Unit) {
        if (supervisorId.isBlank()) {
            callback(false, "Supervisor not found")
            return
        }
        usersRef.child(supervisorId).get()
            .addOnSuccessListener { snap ->
                if (!snap.exists()) {
                    callback(false, "Supervisor not found")
                    return@addOnSuccessListener
                }
                val fullName = snap.child("fullName").value?.toString()?.trim().orEmpty().ifBlank { "Supervisor" }
                val currActive = snap.child("isActive").getValue(Boolean::class.java) ?: false
                val nextState = !currActive
                usersRef.child(supervisorId).child("isActive").setValue(nextState)
                    .addOnSuccessListener {
                        val statusWord = if (nextState) "Active" else "Inactive"
                        callback(true, "$fullName is now $statusWord")
                    }
                    .addOnFailureListener { err ->
                        callback(false, mapFirebaseDatabaseError(err, "Failed to update supervisor status"))
                    }
            }
            .addOnFailureListener { err ->
                callback(false, mapFirebaseDatabaseError(err, "Failed to update supervisor status"))
            }
    }
}
