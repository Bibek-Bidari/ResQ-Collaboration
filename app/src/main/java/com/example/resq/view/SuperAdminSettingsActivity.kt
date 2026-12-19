package com.example.resq.view
import android.content.Intent

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.ui.theme.ResQTheme

class SuperAdminSettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ResqScreenBg
                ) {
                    SuperAdminSettingsScreen()
                }
            }
        }
    }
}

@Composable
fun SuperAdminSettingsScreen() {
    val context = LocalContext.current
    val viewModel: UiOnlySuperAdminSettingsController? = remember { UiOnlySuperAdminSettingsController() }
    var name by remember { mutableStateOf("Rajendra Karki") }
    var phone by remember { mutableStateOf("+977-9851100223") }
    var showEditProfile by remember { mutableStateOf(false) }
    var showChangePassword by remember { mutableStateOf(false) }
    var showNotificationPrefs by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel?.getSettings { ok, model, _ ->
            if (ok) {
                name = model.fullName
                phone = model.phone
            }
        }
    }

    Scaffold(
        bottomBar = { SuperAdminBottomNavBar(selectedTab = 4) }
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
                    userName = name,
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
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Settings",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ResqDarkNavy
                        )

                        // Light Slate Admin Profile Card matching PDF
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            border = BorderStroke(1.dp, ResqBorderColor)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(ResqDarkNavy),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "RK",
                                            color = Color.White,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = name,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ResqDarkNavy
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Admin ID: SA-001",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ResqRedAccent
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                HorizontalDivider(color = ResqBorderColor)
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.Email, contentDescription = null, tint = ResqTextMuted, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("rajendra.karki@resq.gov.np", fontSize = 13.sp, color = ResqDarkNavy)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.Phone, contentDescription = null, tint = ResqTextMuted, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(phone, fontSize = 13.sp, color = ResqDarkNavy)
                                }
                            }
                        }

                        // Settings Menu Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, ResqBorderColor)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ResqSettingsMenuItemRow(
                                    icon = Icons.Outlined.Edit,
                                    label = "Edit Profile",
                                    onClick = { showEditProfile = true }
                                )
                                HorizontalDivider(color = ResqLightSlateBg)
                                ResqSettingsMenuItemRow(
                                    icon = Icons.Outlined.Lock,
                                    label = "Change Password",
                                    onClick = { showChangePassword = true }
                                )
                                HorizontalDivider(color = ResqLightSlateBg)
                                ResqSettingsMenuItemRow(
                                    icon = Icons.Outlined.Notifications,
                                    label = "Notification Preferences",
                                    onClick = { showNotificationPrefs = true }
                                )
                                HorizontalDivider(color = ResqLightSlateBg)
                                ResqSettingsMenuItemRow(
                                    icon = Icons.Outlined.Info,
                                    label = "About ResQ",
                                    onClick = { showAbout = true }
                                )
                            }
                        }

                        Button(
                            onClick = {
                                viewModel?.signOut { _, _ -> }
                                performRoleLogout(context)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ResqSoftRedBg,
                                contentColor = ResqRedAccent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Logout,
                                contentDescription = "Logout",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Logout", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showEditProfile) {
        ResqEditProfileDialog(
            initialName = name,
            initialPhone = phone,
            onDismiss = { showEditProfile = false },
            onSave = { newName, newPhone ->
                if (newName.isNotBlank()) name = newName
                if (newPhone.isNotBlank()) phone = newPhone
                showEditProfile = false
                viewModel?.updateProfile(name, phone) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    if (showChangePassword) {
        ResqRoleChangePasswordDialog(
            onDismiss = { showChangePassword = false },
            onConfirm = { curPw, newPw ->
                showChangePassword = false
                viewModel?.updatePassword(curPw, newPw) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    if (showNotificationPrefs) {
        var criticalAlerts by remember { mutableStateOf(true) }
        var inviteAuditAlerts by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { showNotificationPrefs = false },
            title = { Text("Notification Preferences", fontWeight = FontWeight.Bold, color = ResqDarkNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Critical System Alerts", fontSize = 13.sp)
                        Switch(checked = criticalAlerts, onCheckedChange = { criticalAlerts = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Supervisor Onboarding Alerts", fontSize = 13.sp)
                        Switch(checked = inviteAuditAlerts, onCheckedChange = { inviteAuditAlerts = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNotificationPrefs = false
                        Toast.makeText(context, "Notification preferences saved", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ResqDarkNavy)
                ) {
                    Text("Save")
                }
            }
        )
    }

    if (showAbout) {
        ResqAboutDialog(onDismiss = { showAbout = false })
    }
}

@Preview(showBackground = true)
@Composable
fun SuperAdminSettingsPreview() {
    ResQTheme {
        SuperAdminSettingsScreen()
    }
}


private data class SuperAdminSettingsModel(
    val fullName: String = "Rajendra Karki",
    val adminId: String = "SA-001",
    val email: String = "rajendra.karki@resq.gov.np",
    val phone: String = "+977-9851100223",
    val criticalAlertsEnabled: Boolean = true,
    val inviteAuditAlertsEnabled: Boolean = true
)

private class UiOnlySuperAdminSettingsController {
    fun getSettings(callback: (Boolean, SuperAdminSettingsModel, String) -> Unit) = callback(true, SuperAdminSettingsModel(), "Loaded")
    fun updateProfile(name: String, phone: String, callback: (Boolean, String) -> Unit) = callback(true, "Profile updated (UI Preview)")
    fun updatePassword(curPw: String, newPw: String, callback: (Boolean, String) -> Unit) = callback(true, "Password updated (UI Preview)")
    fun signOut(callback: (Boolean, String) -> Unit) = callback(true, "Signed out (UI Preview)")
}


private fun uiOnlyNavigate(context: android.content.Context, intent: Intent) {
    val target = intent.getStringExtra("UI_TARGET") ?: "Next Screen"
    android.widget.Toast.makeText(context, "UI Preview -> $target", android.widget.Toast.LENGTH_SHORT).show()
}
