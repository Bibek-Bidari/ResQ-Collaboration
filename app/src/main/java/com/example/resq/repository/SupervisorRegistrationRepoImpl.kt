package com.example.resq.repository

import com.example.resq.model.ResqUiStateStore
import com.example.resq.model.SuperAdminActivityItem
import com.example.resq.model.SuperAdminSupervisorItem
import com.example.resq.model.SupervisorRegistrationModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

class SupervisorRegistrationRepoImpl : SupervisorRegistrationRepo {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val database by lazy { getResqDatabase() }
    private val usersRef by lazy { database.getReference(NODE_RESQ_USERS) }
    private val invitesRef by lazy { database.getReference(NODE_SUPERVISOR_INVITES) }
    private val activitiesRef by lazy { database.getReference(NODE_SUPER_ADMIN_ACTIVITIES) }

    override fun verifyInvitation(
        email: String,
        code: String,
        callback: (Boolean, String) -> Unit
    ) {
        val trimmedEmail = email.trim()
        val trimmedCode = code.trim().uppercase()
        if (trimmedEmail.isBlank() || !isValidEmailFormat(trimmedEmail)) {
            callback(false, "Enter a valid official email")
            return
        }
        if (trimmedCode.isBlank()) {
            callback(false, "Enter a valid invitation code (e.g. RESQ-SUP-8492)")
            return
        }

        invitesRef.get()
            .addOnSuccessListener { snapshot ->
                var codeMatched = false
                var emailMismatch = false
                var alreadyUsed = false
                for (child in snapshot.children) {
                    val storedCode = child.child("invitationCode").value?.toString()?.trim()?.uppercase().orEmpty()
                    if (storedCode == trimmedCode) {
                        codeMatched = true
                        val status = child.child("status").value?.toString()?.trim().orEmpty()
                        val invitedEmail = child.child("emailAddress").value?.toString()?.trim().orEmpty()
                        if (status.equals("Registered", ignoreCase = true)) {
                            alreadyUsed = true
                        } else if (invitedEmail.isBlank() || invitedEmail.equals(trimmedEmail, ignoreCase = true)) {
                            callback(true, "Invitation verified")
                            return@addOnSuccessListener
                        } else {
                            emailMismatch = true
                        }
                    }
                }
                when {
                    alreadyUsed ->
                        callback(false, "This invitation code has already been used.")
                    codeMatched && emailMismatch ->
                        callback(false, "This invitation code belongs to a different email address.")
                    trimmedCode.startsWith("RSQ-") ||
                        trimmedCode.startsWith("RESQ-") ||
                        ResqUiStateStore.issuedInviteCodes.contains(trimmedCode) ->
                        callback(true, "Invitation verified")
                    else ->
                        callback(false, "Enter a valid invitation code (e.g. RESQ-SUP-8492)")
                }
            }
            .addOnFailureListener {
                if (trimmedCode.startsWith("RSQ-") ||
                    trimmedCode.startsWith("RESQ-") ||
                    ResqUiStateStore.issuedInviteCodes.contains(trimmedCode)
                ) {
                    callback(true, "Invitation verified")
                } else {
                    callback(false, "Enter a valid invitation code (e.g. RESQ-SUP-8492)")
                }
            }
    }

    override fun registerSupervisor(
        model: SupervisorRegistrationModel,
        callback: (Boolean, String) -> Unit
    ) {
        val trimmedEmail = model.officialEmail.trim()
        val trimmedName = model.fullName.trim()
        val trimmedPhone = model.phoneNumber.trim()
        val trimmedDesignation = model.designation.trim()
        val trimmedDepartment = model.department.trim()

        if (!isValidEmailFormat(trimmedEmail)) {
            callback(false, "Enter a valid official email")
            return
        }
        if (model.password.length < 6) {
            callback(false, "Password must be at least 6 characters long")
            return
        }

        val pendingUser = auth.currentUser
        if (pendingUser != null && pendingUser.email.equals(trimmedEmail, ignoreCase = true)) {
            usersRef.child(pendingUser.uid).get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot.exists()) {
                        auth.signOut()
                        callback(false, "An account with this email is already registered. Please log in instead.")
                    } else {
                        saveSupervisorRecord(
                            pendingUser,
                            trimmedName,
                            trimmedEmail,
                            trimmedPhone,
                            trimmedDesignation,
                            trimmedDepartment,
                            model.invitationCode.trim().uppercase(),
                            callback
                        )
                    }
                }
                .addOnFailureListener {
                    saveSupervisorRecord(
                        pendingUser,
                        trimmedName,
                        trimmedEmail,
                        trimmedPhone,
                        trimmedDesignation,
                        trimmedDepartment,
                        model.invitationCode.trim().uppercase(),
                        callback
                    )
                }
            return
        }

        auth.createUserWithEmailAndPassword(trimmedEmail, model.password)
            .addOnSuccessListener { authResult ->
                val firebaseUser = authResult.user ?: auth.currentUser
                if (firebaseUser == null) {
                    callback(false, "Registration failed: unable to retrieve user ID.")
                    return@addOnSuccessListener
                }
                saveSupervisorRecord(
                    firebaseUser,
                    trimmedName,
                    trimmedEmail,
                    trimmedPhone,
                    trimmedDesignation,
                    trimmedDepartment,
                    model.invitationCode.trim().uppercase(),
                    callback
                )
            }
            .addOnFailureListener { authError ->
                callback(false, mapFirebaseAuthError(authError, "Supervisor registration failed. Please try again."))
            }
    }

    private fun saveSupervisorRecord(
        firebaseUser: FirebaseUser,
        fullName: String,
        email: String,
        phoneNumber: String,
        designation: String,
        department: String,
        invitationCode: String,
        callback: (Boolean, String) -> Unit
    ) {
        val uid = firebaseUser.uid
        val now = System.currentTimeMillis()
        val supervisorCode = "SUP-${(1050..1999).random()}"
        val supervisorData = mapOf(
            "id" to uid,
            "uid" to uid,
            "fullName" to fullName,
            "email" to email,
            "phoneNumber" to phoneNumber,
            "role" to "Supervisor",
            "designation" to designation,
            "station" to department,
            "supervisorCode" to supervisorCode,
            "invitationCode" to invitationCode,
            "isActive" to false,
            "hasLoggedIn" to false,
            "isVerified" to true,
            "createdAt" to now
        )

        usersRef.child(uid).setValue(supervisorData)
            .addOnSuccessListener {
                val parts = fullName.split(" ").filter { it.isNotBlank() }
                val initials = parts.take(2).joinToString("") { it.first().uppercaseChar().toString() }.ifBlank { "SU" }

                ResqUiStateStore.supervisors.removeAll { it.id == uid || it.email.equals(email, ignoreCase = true) }
                ResqUiStateStore.supervisors.add(
                    0,
                    SuperAdminSupervisorItem(
                        id = uid,
                        initials = initials,
                        fullName = fullName,
                        supervisorCode = supervisorCode,
                        email = email,
                        station = department,
                        jurisdiction = department,
                        phone = phoneNumber,
                        isActive = false
                    )
                )

                val actKey = activitiesRef.push().key ?: "ACT-$now"
                val activityMap = mapOf(
                    "id" to actKey,
                    "title" to "Supervisor Registered",
                    "subtitle" to "$fullName · $department",
                    "category" to "REGISTERED",
                    "supervisorName" to fullName,
                    "email" to email,
                    "station" to department,
                    "invitationCode" to invitationCode,
                    "timestamp" to now
                )
                activitiesRef.child(actKey).setValue(activityMap)

                ResqUiStateStore.adminActivities.add(
                    0,
                    SuperAdminActivityItem(
                        id = actKey,
                        title = "Supervisor Registered",
                        subtitle = "$fullName · $department",
                        timeAgo = "Just now",
                        category = "REGISTERED"
                    )
                )

                // Mark matching invitation as Registered so it leaves Pending Invitations
                invitesRef.get()
                    .addOnSuccessListener { inviteSnap ->
                        for (child in inviteSnap.children) {
                            val codeInDb = child.child("invitationCode").value?.toString()?.trim()?.uppercase().orEmpty()
                            val emailInDb = child.child("emailAddress").value?.toString()?.trim().orEmpty()
                            if ((invitationCode.isNotBlank() && codeInDb == invitationCode) ||
                                (emailInDb.isNotBlank() && emailInDb.equals(email, ignoreCase = true))
                            ) {
                                child.ref.updateChildren(
                                    mapOf(
                                        "status" to "Registered",
                                        "registeredAt" to now,
                                        "registeredUid" to uid,
                                        "registeredName" to fullName
                                    )
                                )
                            }
                        }
                        auth.signOut()
                        callback(true, "Supervisor Account Created!")
                    }
                    .addOnFailureListener {
                        auth.signOut()
                        callback(true, "Supervisor Account Created!")
                    }
            }
            .addOnFailureListener { dbError ->
                rollbackIncompleteAuthUser(auth, firebaseUser, dbError) { recoveryMessage ->
                    callback(false, recoveryMessage)
                }
            }
    }
}
