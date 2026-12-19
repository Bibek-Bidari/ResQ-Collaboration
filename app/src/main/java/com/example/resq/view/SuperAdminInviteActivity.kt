package com.example.resq.view

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.ui.theme.ResQTheme

class SuperAdminInviteActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ResqScreenBg
                ) {
                    SuperAdminInviteScreen()
                }
            }
        }
    }
}

@Composable
fun SuperAdminInviteScreen() {
    val context = LocalContext.current
    val viewModel: UiOnlySuperAdminInviteController? = remember { UiOnlySuperAdminInviteController() }

    val stations = listOf(
        "Lalitpur District Police Office",
        "Kathmandu Metropolitan HQ",
        "Pokhara Metro Police Circle",
        "Bhaktapur District Police Office"
    )

    var fullName by remember { mutableStateOf("") }
    var emailAddress by remember { mutableStateOf("") }
    var assignedStation by remember { mutableStateOf(stations.first()) }
    var stationDropdownExpanded by remember { mutableStateOf(false) }
    var generatedCode by remember { mutableStateOf<String?>(null) }
    var generatedEmail by remember { mutableStateOf("") }
    var generatedStation by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = { SuperAdminBottomNavBar(selectedTab = 2) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(ResqScreenBg)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                ResqHeroBannerHeader(
                    userName = "Rajendra Karki",
                    userRoleLabel = "Super Admin · SA-001",
                    initials = "RK"
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .offset(y = (-20).dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "INVITATION-ONLY ONBOARDING",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ResqRedAccent,
                            letterSpacing = 0.6.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Invite Supervisor",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ResqDarkNavy
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Generate a unique code and link for a new supervisor to register.",
                            fontSize = 12.sp,
                            color = ResqTextMuted,
                            lineHeight = 17.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        InviteLabel("Supervisor Full Name (Optional)")
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            placeholder = { Text("e.g. Anita Basnet", color = Color(0xFF94A3B8)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        InviteLabel("Email Address *")
                        OutlinedTextField(
                            value = emailAddress,
                            onValueChange = { emailAddress = it },
                            placeholder = { Text("name@resq.gov.np", color = Color(0xFF94A3B8)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        InviteLabel("Assigned Police Station")
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = assignedStation,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = {
                                    IconButton(onClick = { stationDropdownExpanded = true }) {
                                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Select Station")
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { stationDropdownExpanded = true }
                            )
                            DropdownMenu(
                                expanded = stationDropdownExpanded,
                                onDismissRequest = { stationDropdownExpanded = false }
                            ) {
                                stations.forEach { st ->
                                    DropdownMenuItem(
                                        text = { Text(st) },
                                        onClick = {
                                            assignedStation = st
                                            stationDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                if (isGenerating) return@Button
                                isGenerating = true
                                viewModel?.generateInvitation(
                                    fullName = fullName,
                                    email = emailAddress,
                                    station = assignedStation,
                                    jurisdiction = ""
                                ) { ok, inviteModel, msg ->
                                    isGenerating = false
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    if (ok && inviteModel != null) {
                                        generatedCode = inviteModel.invitationCode
                                        generatedEmail = inviteModel.emailAddress
                                        generatedStation = inviteModel.assignedStation
                                        launchSupervisorInviteEmail(
                                            context = context,
                                            recipientEmail = inviteModel.emailAddress,
                                            recipientName = inviteModel.fullName,
                                            station = inviteModel.assignedStation,
                                            code = inviteModel.invitationCode,
                                            link = inviteModel.invitationLink
                                        )
                                    }
                                } ?: run { isGenerating = false }
                            },
                            enabled = !isGenerating,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ResqRedAccent,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(Icons.Default.VpnKey, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generate Invitation", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        generatedCode?.let { code ->
                            val inviteLink = "https://resq.gov.np/register/$code"
                            Spacer(modifier = Modifier.height(16.dp))

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                border = BorderStroke(1.dp, ResqBorderColor)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(ResqSuccessGreen),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Invitation Generated Successfully",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ResqDarkNavy
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White,
                                        border = BorderStroke(1.dp, ResqBorderColor),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = "UNIQUE INVITATION CODE",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = ResqTextMuted
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = code,
                                                fontSize = 19.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = ResqDarkNavy,
                                                letterSpacing = 0.8.sp
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White,
                                        border = BorderStroke(1.dp, ResqBorderColor),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = "INVITATION LINK",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = ResqTextMuted
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = inviteLink,
                                                fontSize = 12.sp,
                                                color = ResqDarkNavy
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Outlined.AccessTime, contentDescription = null, tint = ResqTextMuted, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Expires in 48 hours · Single-use invitation",
                                            fontSize = 11.sp,
                                            color = ResqTextMuted
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                clipboard.setPrimaryClip(ClipData.newPlainText("Supervisor Invite", code))
                                                Toast.makeText(context, "Copied $code", Toast.LENGTH_SHORT).show()
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = ResqDarkNavy, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text("Copy Invitation\nCode", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ResqDarkNavy)
                                        }

                                        Button(
                                            onClick = {
                                                launchSupervisorInviteEmail(
                                                    context = context,
                                                    recipientEmail = generatedEmail.ifBlank { emailAddress.trim() },
                                                    recipientName = fullName.trim(),
                                                    station = generatedStation.ifBlank { assignedStation },
                                                    code = code,
                                                    link = inviteLink
                                                )
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ResqDarkNavy),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Outlined.Email, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text("Send Email", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    OutlinedButton(
                                        onClick = {
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, "ResQ Supervisor Invitation Code: $code\nLink: $inviteLink")
                                            }
                                            uiOnlyNavigate(context, Intent.createChooser(shareIntent, "Share Invitation"))
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Outlined.Share, contentDescription = null, tint = ResqDarkNavy, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Share Invitation", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ResqDarkNavy)
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = "Preview Supervisor Registration Flow →",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ResqRedAccent,
                                        textDecoration = TextDecoration.Underline,
                                        modifier = Modifier.clickable {
                                            uiOnlyNavigate(context, 
                                                Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "SupervisorRegistration").apply {
                                                    putExtra("INVITE_EMAIL", (generatedEmail.ifBlank { emailAddress }).trim())
                                                    putExtra("INVITE_CODE", code)
                                                }
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun launchSupervisorInviteEmail(
    context: Context,
    recipientEmail: String,
    recipientName: String,
    station: String,
    code: String,
    link: String
) {
    val greeting = if (recipientName.isNotBlank()) "Hello $recipientName," else "Hello,"
    val body = buildString {
        appendLine(greeting)
        appendLine()
        appendLine("You have been invited as a ResQ Police Supervisor for $station.")
        appendLine("Use the following details to create your Supervisor account in the ResQ app:")
        appendLine()
        appendLine("Invitation Code: $code")
        appendLine("Email: $recipientEmail")
        appendLine("Registration Link: $link")
        appendLine()
        appendLine("Thank you,")
        appendLine("ResQ Super Admin Command")
    }
    val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:${Uri.encode(recipientEmail)}")
        putExtra(Intent.EXTRA_EMAIL, arrayOf(recipientEmail))
        putExtra(Intent.EXTRA_SUBJECT, "ResQ Supervisor Invitation Code: $code")
        putExtra(Intent.EXTRA_TEXT, body)
    }
    val started = runCatching {
        uiOnlyNavigate(context, Intent.createChooser(emailIntent, "Send Supervisor Invitation Email"))
    }.isSuccess
    if (!started) {
        Toast.makeText(
            context,
            "No email app configured on this device. Copy or share code $code below.",
            Toast.LENGTH_LONG
        ).show()
    }
}

@Composable
private fun InviteLabel(label: String) {
    Text(
        text = label,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF1E293B),
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Preview(showBackground = true)
@Composable
fun SuperAdminInvitePreview() {
    ResQTheme {
        SuperAdminInviteScreen()
    }
}


private data class SuperAdminInviteModel(
    var id: String = "",
    val fullName: String = "",
    val emailAddress: String = "",
    val assignedStation: String = "Lalitpur District Police Office",
    val jurisdiction: String = "",
    val invitationCode: String = "RESQ-SUP-8492",
    val invitationLink: String = "https://resq.app/invite/RESQ-SUP-8492",
    val status: String = "Pending",
    val createdAt: Long = System.currentTimeMillis()
)

private class UiOnlySuperAdminInviteController {
    fun generateInvitation(
        fullName: String,
        email: String,
        station: String,
        jurisdiction: String,
        callback: (Boolean, SuperAdminInviteModel?, String) -> Unit
    ) {
        if (fullName.isBlank() || email.isBlank()) {
            callback(false, null, "Please fill name and email")
        } else {
            val code = "RESQ-SUP-8492"
            callback(
                true,
                SuperAdminInviteModel(
                    fullName = fullName,
                    emailAddress = email,
                    assignedStation = station,
                    jurisdiction = jurisdiction,
                    invitationCode = code,
                    invitationLink = "https://resq.app/invite/$code"
                ),
                "Invitation generated (UI Preview)"
            )
        }
    }
}


private fun uiOnlyNavigate(context: android.content.Context, intent: Intent) {
    val target = intent.getStringExtra("UI_TARGET") ?: "Next Screen"
    android.widget.Toast.makeText(context, "UI Preview -> $target", android.widget.Toast.LENGTH_SHORT).show()
}
