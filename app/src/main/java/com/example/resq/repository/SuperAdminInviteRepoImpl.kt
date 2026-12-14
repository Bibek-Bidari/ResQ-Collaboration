package com.example.resq.repository

import com.example.resq.model.ResqUiStateStore
import com.example.resq.model.SuperAdminActivityItem
import com.example.resq.model.SuperAdminInviteModel
import kotlin.random.Random

class SuperAdminInviteRepoImpl : SuperAdminInviteRepo {
    private val database by lazy { getResqDatabase() }
    private val ref by lazy { database.getReference(NODE_SUPERVISOR_INVITES) }
    private val activitiesRef by lazy { database.getReference(NODE_SUPER_ADMIN_ACTIVITIES) }

    override fun generateInvitation(
        fullName: String,
        email: String,
        station: String,
        jurisdiction: String,
        callback: (Boolean, SuperAdminInviteModel?, String) -> Unit
    ) {
        val trimmedName = fullName.trim()
        val trimmedEmail = email.trim()
        val trimmedStation = station.trim()
        if (trimmedEmail.isBlank() || !isValidEmailFormat(trimmedEmail)) {
            callback(false, null, "Please enter a valid email address")
            return
        }
        if (trimmedStation.isBlank()) {
            callback(false, null, "Please select an assigned police station")
            return
        }

        val now = System.currentTimeMillis()
        val code = "RESQ-SUP-${Random.nextInt(1000, 9999)}"
        val link = "https://resq.gov.np/register/$code"
        val key = ref.push().key ?: code
        val model = SuperAdminInviteModel(
            id = key,
            fullName = trimmedName,
            emailAddress = trimmedEmail,
            assignedStation = trimmedStation,
            jurisdiction = jurisdiction.trim(),
            invitationCode = code,
            invitationLink = link,
            status = "Pending",
            createdAt = now
        )

        ref.child(key).setValue(model)
            .addOnSuccessListener {
                val actKey = activitiesRef.push().key ?: "ACT-$now"
                val displayTarget = if (trimmedName.isNotBlank()) "$trimmedName ($trimmedEmail)" else trimmedEmail
                val activityMap = mapOf(
                    "id" to actKey,
                    "title" to "Invitation Sent",
                    "subtitle" to "$displayTarget · $trimmedStation",
                    "category" to "INVITED",
                    "supervisorName" to trimmedName,
                    "email" to trimmedEmail,
                    "station" to trimmedStation,
                    "invitationCode" to code,
                    "timestamp" to now
                )
                activitiesRef.child(actKey).setValue(activityMap)

                ResqUiStateStore.issuedInviteCodes.add(0, code)
                ResqUiStateStore.adminActivities.add(
                    0,
                    SuperAdminActivityItem(
                        id = actKey,
                        title = "Invitation Sent",
                        subtitle = "$displayTarget · $trimmedStation",
                        timeAgo = "Just now",
                        category = "INVITED"
                    )
                )
                callback(true, model, "Invitation $code generated!")
            }
            .addOnFailureListener { err ->
                callback(false, null, mapFirebaseDatabaseError(err, "Failed to generate invitation"))
            }
    }
}
