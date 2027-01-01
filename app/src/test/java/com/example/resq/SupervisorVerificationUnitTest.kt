package com.example.resq

import com.example.resq.model.ResqUiStateStore
import com.example.resq.repository.OFFICER_VERIFICATION_PENDING_MESSAGE
import com.example.resq.repository.OFFICER_VERIFICATION_REJECTED_MESSAGE
import com.example.resq.repository.SupervisorOfficerVerificationRepoImpl
import com.example.resq.repository.evaluateOfficerVerificationAccess
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SupervisorVerificationUnitTest {

    @Test
    fun officerVerificationGate_blocksPendingAndRejected_andAllowsApproved() {
        assertEquals(
            OFFICER_VERIFICATION_PENDING_MESSAGE,
            evaluateOfficerVerificationAccess(isVerified = false, verificationStatus = "Pending")
        )
        assertEquals(
            OFFICER_VERIFICATION_REJECTED_MESSAGE,
            evaluateOfficerVerificationAccess(isVerified = false, verificationStatus = "Rejected")
        )
        assertNull(
            evaluateOfficerVerificationAccess(isVerified = true, verificationStatus = "Approved")
        )
    }

    @Test
    fun supervisorVerificationRepo_updatesPendingApplicationToApprovedAndRejected() {
        val repo = SupervisorOfficerVerificationRepoImpl()

        var approvedOk = false
        repo.updateOfficerStatus("VER-01", "Approved") { ok, msg ->
            approvedOk = ok
            assertTrue(msg.contains("Approved", ignoreCase = true))
        }
        assertTrue(approvedOk)
        assertEquals("Approved", ResqUiStateStore.supervisorVerifications.first { it.id == "VER-01" }.status)

        var rejectedOk = false
        repo.updateOfficerStatus("VER-02", "Rejected") { ok, msg ->
            rejectedOk = ok
            assertNotNull(msg)
        }
        assertTrue(rejectedOk)
        assertEquals("Rejected", ResqUiStateStore.supervisorVerifications.first { it.id == "VER-02" }.status)
    }
}
