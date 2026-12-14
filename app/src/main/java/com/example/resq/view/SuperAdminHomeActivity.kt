package com.example.resq.view

import android.content.Intent
import android.os.Bundle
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.resq.model.SuperAdminHomeModel
import com.example.resq.repository.SuperAdminHomeRepoImpl
import com.example.resq.ui.theme.ResQTheme
import com.example.resq.viewmodel.SuperAdminHomeViewModel

class SuperAdminHomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val adminName = intent?.getStringExtra("USER_NAME") ?: "Rajendra Karki"
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ResqScreenBg
                ) {
                    SuperAdminHomeScreen(adminName = adminName)
                }
            }
        }
    }
}

@Composable
fun SuperAdminHomeScreen(
    adminName: String = "Rajendra Karki",
    viewModel: SuperAdminHomeViewModel? = if (LocalInspectionMode.current) null else remember {
        runCatching { SuperAdminHomeViewModel(SuperAdminHomeRepoImpl()) }.getOrNull()
    }
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var homeModel by remember { mutableStateOf(SuperAdminHomeModel(adminName = adminName)) }
    var showAllActivities by remember { mutableStateOf(false) }

    LaunchedEffect(adminName, viewModel) {
        viewModel?.getHomeOverview(adminName) { ok, model, _ ->
            if (ok) homeModel = model
        }
    }

    DisposableEffect(lifecycleOwner, adminName, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel?.getHomeOverview(adminName) { ok, model, _ ->
                    if (ok) homeModel = model
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val activities = homeModel.recentActivities
    val totalSupervisors = homeModel.totalSupervisors
    val activeSupervisors = homeModel.activeSupervisors
    val pendingInvites = homeModel.pendingInvitations

    Scaffold(
        bottomBar = { SuperAdminBottomNavBar(selectedTab = 0) }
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
                    userName = adminName,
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
                            text = "SUPER ADMIN PORTAL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ResqRedAccent,
                            letterSpacing = 0.7.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Welcome, Super Admin",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ResqDarkNavy
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${adminName.ifBlank { "Rajendra Karki" }} · Central Command Nepal",
                            fontSize = 12.sp,
                            color = ResqTextMuted
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ResqKpiGridCard(
                                value = "$totalSupervisors",
                                label = "Total Supervisors",
                                badgeLabel = "TOTAL",
                                icon = Icons.Outlined.Group,
                                iconTint = Color(0xFF2563EB),
                                iconBg = Color(0xFFDBEAFE),
                                badgeBg = ResqLightSlateBg,
                                badgeTextColor = ResqDarkNavy,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    context.startActivity(Intent(context, SuperAdminSupervisorsActivity::class.java))
                                }
                            )
                            ResqKpiGridCard(
                                value = "$activeSupervisors",
                                label = "Active Supervisors",
                                badgeLabel = "ACTIVE",
                                icon = Icons.Outlined.VerifiedUser,
                                iconTint = ResqSuccessGreen,
                                iconBg = ResqSuccessGreenBg,
                                badgeBg = ResqSuccessGreenBg,
                                badgeTextColor = ResqSuccessGreen,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ResqKpiGridCard(
                                value = "$pendingInvites",
                                label = "Invited Supervisors",
                                badgeLabel = "INVITED",
                                icon = Icons.Outlined.MarkEmailRead,
                                iconTint = ResqWarningAmber,
                                iconBg = ResqWarningAmberBg,
                                badgeBg = ResqWarningAmberBg,
                                badgeTextColor = ResqWarningAmber,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    context.startActivity(Intent(context, SuperAdminInviteActivity::class.java))
                                }
                            )
                            ResqKpiGridCard(
                                value = "${homeModel.totalPoliceOfficers}",
                                label = "Total Police Officers",
                                badgeLabel = "FORCE",
                                icon = Icons.Default.Shield,
                                iconTint = ResqRedAccent,
                                iconBg = ResqSoftRedBg,
                                badgeBg = ResqSoftRedBg,
                                badgeTextColor = ResqRedAccent,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = "Quick Actions",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = ResqDarkNavy
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    context.startActivity(Intent(context, SuperAdminInviteActivity::class.java))
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ResqRedAccent,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(vertical = 12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Invite Supervisor", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    context.startActivity(Intent(context, SuperAdminSupervisorsActivity::class.java))
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ResqDarkNavy,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(vertical = 12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.Group, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("View Supervisors", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent Activity",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = ResqDarkNavy
                            )
                            Text(
                                text = if (showAllActivities) "Show Less" else "See All",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = ResqRedAccent,
                                modifier = Modifier.clickable { showAllActivities = !showAllActivities }
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val displayList = if (showAllActivities) activities else activities.take(5)
                        if (displayList.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, ResqBorderColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No recent activity yet. Invite a supervisor to get started.",
                                    fontSize = 12.sp,
                                    color = ResqTextMuted,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            displayList.forEach { act ->
                                val (bg, fg, ico) = when (act.category) {
                                    "INVITED" -> Triple(ResqWarningAmberBg, ResqWarningAmber, Icons.Outlined.PersonAdd)
                                    "REGISTERED" -> Triple(Color(0xFFDBEAFE), Color(0xFF1E40AF), Icons.Outlined.AssignmentTurnedIn)
                                    else -> Triple(ResqSuccessGreenBg, ResqSuccessGreen, Icons.Outlined.VerifiedUser)
                                }
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, ResqBorderColor)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(bg),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(ico, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = act.title,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = ResqDarkNavy
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = act.subtitle,
                                                fontSize = 12.sp,
                                                color = ResqTextMuted
                                            )
                                        }
                                        Text(
                                            text = act.timeAgo,
                                            fontSize = 11.sp,
                                            color = ResqTextMuted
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
    }
}

@Preview(showBackground = true)
@Composable
fun SuperAdminHomePreview() {
    ResQTheme {
        SuperAdminHomeScreen(viewModel = null)
    }
}
