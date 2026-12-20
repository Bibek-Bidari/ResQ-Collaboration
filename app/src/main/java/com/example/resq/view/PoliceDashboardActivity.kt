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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.ui.theme.ResQTheme

class PoliceDashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val officerName = intent?.getStringExtra("USER_NAME") ?: "SI Bikram Thapa"
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ResqScreenBg
                ) {
                    PoliceDashboardScreen(officerName = officerName)
                }
            }
        }
    }
}

@Composable
fun PoliceDashboardScreen(
    officerName: String = "SI Bikram Thapa"
) {
    val context = LocalContext.current
    val viewModel: UiOnlyPoliceDashboardController? = remember { UiOnlyPoliceDashboardController() }
    var dashboardData by remember { mutableStateOf(PoliceDashboardModel(officerName = officerName)) }

    LaunchedEffect(officerName, viewModel) {
        viewModel?.getPoliceDashboardData(officerName) { ok, model, _ ->
            if (ok) dashboardData = model
        }
    }

    val onDuty = dashboardData.onDuty
    val incoming = dashboardData.incomingAssignment
    val currentActive = dashboardData.activeAssignment

    Scaffold(
        bottomBar = { PoliceBottomNavBar(selectedTab = 0) }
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
                    userName = officerName,
                    userRoleLabel = "Nepal Police · NP-2041",
                    initials = "BT"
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "NEPAL POLICE PORTAL",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ResqRedAccent,
                                    letterSpacing = 0.7.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Good Morning, Officer",
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ResqDarkNavy
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${officerName.ifBlank { "SI Bikram Thapa" }} · NP-2041 · Unit Ktm-04",
                                    fontSize = 12.sp,
                                    color = ResqTextMuted
                                )
                            }
                            ResqStatusChip(
                                text = if (onDuty) "● ON DUTY" else "OFF DUTY",
                                bgColor = if (onDuty) ResqSuccessGreenBg else ResqLightSlateBg,
                                textColor = if (onDuty) ResqSuccessGreen else ResqTextMuted
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Availability Switch Row
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, ResqBorderColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Smart Dispatch Availability",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ResqDarkNavy
                                    )
                                    Text(
                                        text = if (onDuty) "Live GPS active for nearest-unit assignment" else "Duty paused — no automatic alerts",
                                        fontSize = 11.sp,
                                        color = ResqTextMuted
                                    )
                                }
                                Switch(
                                    checked = onDuty,
                                    onCheckedChange = { newDuty ->
                                        viewModel?.setOnDutyStatus(newDuty) { _, msg ->
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                            viewModel.getPoliceDashboardData(officerName) { ok, model, _ -> if (ok) dashboardData = model }
                                        }
                                    },
                                    colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF16A34A))
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ResqKpiGridCard(
                                value = "${dashboardData.pendingAssignmentsCount}",
                                label = "New Assignments",
                                badgeLabel = "PENDING",
                                icon = Icons.Outlined.NotificationImportant,
                                iconTint = ResqRedAccent,
                                iconBg = ResqSoftRedBg,
                                badgeBg = ResqSoftRedBg,
                                badgeTextColor = ResqRedAccent,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    uiOnlyNavigate(context, Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "PoliceAssignmentsActivity"))
                                }
                            )
                            ResqKpiGridCard(
                                value = "${dashboardData.activeResponseCount}",
                                label = "Active Response",
                                badgeLabel = "ACTIVE",
                                icon = Icons.Default.Shield,
                                iconTint = ResqWarningAmber,
                                iconBg = ResqWarningAmberBg,
                                badgeBg = ResqWarningAmberBg,
                                badgeTextColor = ResqWarningAmber,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    uiOnlyNavigate(context, Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "PoliceAssignmentsActivity"))
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ResqKpiGridCard(
                                value = "${dashboardData.resolvedTodayCount}",
                                label = "Resolved Cases",
                                badgeLabel = "TODAY",
                                icon = Icons.Outlined.CheckCircle,
                                iconTint = ResqSuccessGreen,
                                iconBg = ResqSuccessGreenBg,
                                badgeBg = ResqSuccessGreenBg,
                                badgeTextColor = ResqSuccessGreen,
                                modifier = Modifier.weight(1f)
                            )
                            ResqKpiGridCard(
                                value = "4m",
                                label = "Response Time",
                                badgeLabel = "AVG ETA",
                                icon = Icons.Outlined.Speed,
                                iconTint = Color(0xFF1E40AF),
                                iconBg = Color(0xFFDBEAFE),
                                badgeBg = Color(0xFFDBEAFE),
                                badgeTextColor = Color(0xFF1E40AF),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (incoming != null) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = ResqDarkNavy)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "INCOMING AUTO-DISPATCH · ${incoming.assignmentId}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFFCA5A5)
                                        )
                                        ResqStatusChip(
                                            text = "${incoming.severity} SEVERITY",
                                            bgColor = ResqWarningAmberBg,
                                            textColor = ResqWarningAmber
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = incoming.title,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${incoming.distanceKm} away · ${incoming.description}",
                                        fontSize = 12.sp,
                                        color = Color(0xFFCBD5E1),
                                        lineHeight = 17.sp
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                viewModel?.acceptIncomingAssignment(incoming.assignmentId) { ok, msg ->
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                    if (ok) {
                                                        uiOnlyNavigate(context, Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "PoliceAssignmentsActivity"))
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ResqRedAccent),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(42.dp)
                                        ) {
                                            Text("Accept Dispatch", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                viewModel?.declineIncomingAssignment(incoming.assignmentId) { _, msg ->
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                    viewModel.getPoliceDashboardData(officerName) { ok, model, _ -> if (ok) dashboardData = model }
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, Color(0xFF334155)),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = Color(0xFF1E293B),
                                                contentColor = Color.White
                                            ),
                                            modifier = Modifier
                                                .weight(0.8f)
                                                .height(42.dp)
                                        ) {
                                            Text("Decline", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        if (currentActive != null) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Active Assignment",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = ResqDarkNavy
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, ResqBorderColor)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${currentActive.assignmentId} · ${currentActive.timeAgo}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ResqTextMuted
                                        )
                                        ResqStatusChip(
                                            text = currentActive.status,
                                            bgColor = Color(0xFFDBEAFE),
                                            textColor = Color(0xFF1E40AF)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = currentActive.title,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ResqDarkNavy
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "Citizen: ${currentActive.citizenName} · ${currentActive.citizenPhone}",
                                        fontSize = 12.sp,
                                        color = ResqTextMuted
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                uiOnlyNavigate(context, Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "PoliceAssignmentsActivity"))
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ResqDarkNavy),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp)
                                        ) {
                                            Text("Open Assignment", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                launchDirectGoogleMapsNavigation(
                                                    context = context,
                                                    latitude = currentActive.latitude,
                                                    longitude = currentActive.longitude,
                                                    label = currentActive.location
                                                )
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp)
                                        ) {
                                            Text("Start Navigation", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ResqDarkNavy)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PoliceDashboardPreview() {
    ResQTheme {
        PoliceDashboardScreen()
    }
}


private data class PoliceDashAssignmentItem(
    val assignmentId: String,
    val title: String,
    val category: String,
    val location: String,
    val distanceKm: String,
    val etaText: String,
    val severity: String,
    val status: String,
    val timeAgo: String,
    val citizenName: String,
    val citizenPhone: String,
    val coordinatesText: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val notes: String = ""
)

private data class PoliceDashboardModel(
    val officerName: String = "SI Bikram Thapa",
    val badgeId: String = "NP-2041",
    val unitCode: String = "Unit Ktm-04",
    val onDuty: Boolean = true,
    val pendingAssignmentsCount: Int = 1,
    val activeResponseCount: Int = 1,
    val resolvedTodayCount: Int = 7,
    val avgEtaText: String = "4m",
    val incomingAssignment: PoliceDashAssignmentItem? = PoliceDashAssignmentItem("#RQ-4821", "Road Accident — Thamel Marg", "Road Accident", "Thamel Marg, Kathmandu", "0.9 km", "ETA 4m", "HIGH", "PENDING", "2m ago", "Aarav Shrestha", "+977-9841-234567", "27.7154, 85.3123", "Two-wheeler collision near Thamel Chowk.", 27.7154, 85.3123),
    val activeAssignment: PoliceDashAssignmentItem? = PoliceDashAssignmentItem("#RQ-4818", "Theft / Crime — Lazimpat", "Theft / Crime", "Lazimpat Rd, Kathmandu", "1.3 km", "ETA 6m", "HIGH", "ON THE WAY", "11m ago", "Suman Karki", "+977-9841-220194", "27.7212, 85.3192", "Purse snatching near bus stop.", 27.7212, 85.3192)
)

private class UiOnlyPoliceDashboardController {
    private var current = PoliceDashboardModel()
    fun getPoliceDashboardData(officerNameHint: String? = null, callback: (Boolean, PoliceDashboardModel, String) -> Unit) {
        callback(true, current.copy(officerName = officerNameHint?.takeIf { it.isNotBlank() } ?: current.officerName), "Loaded")
    }
    fun setOnDutyStatus(onDuty: Boolean, callback: (Boolean, String) -> Unit) {
        current = current.copy(onDuty = onDuty)
        callback(true, if (onDuty) "Officer now On Duty (UI Preview)" else "Officer now Off Duty (UI Preview)")
    }
    fun acceptIncomingAssignment(id: String, callback: (Boolean, String) -> Unit) {
        callback(true, "Assignment accepted (UI Preview)")
    }
    fun declineIncomingAssignment(id: String, callback: (Boolean, String) -> Unit) {
        callback(true, "Assignment declined (UI Preview)")
    }
}


private fun uiOnlyNavigate(context: android.content.Context, intent: Intent) {
    val target = intent.getStringExtra("UI_TARGET") ?: "Next Screen"
    android.widget.Toast.makeText(context, "UI Preview -> $target", android.widget.Toast.LENGTH_SHORT).show()
}
