package com.example.resq.view

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AltRoute
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.R
import com.example.resq.ui.theme.ResQTheme

class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialRole = intent?.getStringExtra("USER_ROLE") ?: "Citizen"
        val initialName = intent?.getStringExtra("USER_NAME") ?: "Citizen"
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF1F5F9)
                ) {
                    DashboardScreen(
                        initialRole = initialRole,
                        initialName = initialName
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardScreen(
    initialRole: String = "Citizen",
    initialName: String = "Citizen"
) {
    val context = LocalContext.current
    val viewModel: UiOnlyDashboardController? = remember { UiOnlyDashboardController() }

    var dashboardData by remember {
        mutableStateOf(
            DashboardModel(
                userName = initialName,
                userRole = initialRole
            )
        )
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    var isProfileMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel, initialRole) {
        viewModel?.observeDashboardData(initialRole) { success, model, _ ->
            if (success) {
                dashboardData = model
            }
        }
    }

    Scaffold(
        bottomBar = {
            DashboardBottomNavBar(
                selectedTab = selectedTab,
                onTabSelected = { tabIndex ->
                    selectedTab = tabIndex
                    when (tabIndex) {
                        1 -> uiOnlyNavigate(context, Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "MyReportsActivity"))
                        2 -> uiOnlyNavigate(context, Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "MapActivity"))
                        3 -> uiOnlyNavigate(context, Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "SupportActivity"))
                        4 -> uiOnlyNavigate(context, Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "SettingsActivity"))
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFEBEFF5))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Top Header Section with Banner, Notification Bell & Profile Avatar
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.police_banner),
                        contentDescription = "Header Banner",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Top Bar Action Buttons Row (Bell + Profile)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Notification Bell with Badge Count
                        Box {
                            IconButton(
                                onClick = {
                                    uiOnlyNavigate(context, Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "NotificationsActivity"))
                                },
                                modifier = Modifier
                                    .size(40.dp)
                                    .shadow(4.dp, CircleShape)
                                    .background(Color.White, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = "Notifications",
                                    tint = Color(0xFF0F172A),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Red Badge Counter "3"
                            if (dashboardData.notificationCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 2.dp, y = (-2).dp)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFD31B39)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${dashboardData.notificationCount}",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        // Profile Avatar Pill Box with Dropdown Arrow
                        Box {
                            Box(
                                modifier = Modifier
                                    .height(40.dp)
                                    .shadow(4.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .clickable {
                                        isProfileMenuExpanded = true
                                    }
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.Person,
                                        contentDescription = "User Profile",
                                        tint = Color(0xFF0F172A),
                                        modifier = Modifier.size(20.dp)
                                    )

                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Dropdown Arrow",
                                        tint = Color(0xFF64748B),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = isProfileMenuExpanded,
                                onDismissRequest = { isProfileMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = dashboardData.userName.ifBlank { "ResQ User" },
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = Color(0xFF0F172A)
                                            )
                                            Text(
                                                text = dashboardData.userRole,
                                                fontSize = 12.sp,
                                                color = Color(0xFF64748B)
                                            )
                                        }
                                    },
                                    onClick = { isProfileMenuExpanded = false }
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Logout",
                                            color = Color(0xFFD31B39),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    onClick = {
                                        isProfileMenuExpanded = false
                                        viewModel?.signOut()
                                        val intent = Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "ResqLoginActivity").apply {
                                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                        }
                                        uiOnlyNavigate(context, intent)
                                        (context as? ComponentActivity)?.finish()
                                    }
                                )
                            }
                        }
                    }
                }

                // Main Content Area inside Card Container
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
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Title: Need Help? We're Here!
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = buildAnnotatedString {
                                    append("Need Help? We're ")
                                    withStyle(style = SpanStyle(color = Color(0xFFD31B39))) {
                                        append("Here!")
                                    }
                                },
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0F172A)
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Report an emergency or request assistance instantly.",
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Box(
                                modifier = Modifier
                                    .width(60.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color(0xFFD31B39))
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Emergency Call Action Card Banner (Tap to call police 100)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val intent = Intent(Intent.ACTION_DIAL).apply {
                                        data = Uri.parse("tel:${dashboardData.emergencyPhone}")
                                    }
                                    uiOnlyNavigate(context, intent)
                                },
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, Color(0xFFFFE4E6)),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF1F2)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Red Circle Call Icon
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFD31B39)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Phone,
                                            contentDescription = "Call Icon",
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column {
                                        Text(
                                            text = "Emergency Call",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A)
                                        )

                                        Spacer(modifier = Modifier.height(2.dp))

                                        Text(
                                            text = "Tap to call police (${dashboardData.emergencyPhone}) immediately",
                                            fontSize = 12.sp,
                                            color = Color(0xFF64748B)
                                        )
                                    }
                                }

                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Arrow",
                                    tint = Color(0xFF0F172A),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // 4 Quick Action Cards Grid (2x2)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Card 1: Report Incident
                            QuickActionCard(
                                title = "Report\nIncident",
                                iconResId = null,
                                vectorIcon = Icons.Outlined.Shield,
                                onClick = {
                                    uiOnlyNavigate(context, Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "ReportIncidentActivity"))
                                },
                                modifier = Modifier.weight(1f)
                            )

                            // Card 2: Request Ambulance (Using Ambulance Image/Icon!)
                            QuickActionCard(
                                title = "Request\nAmbulance",
                                iconResId = R.drawable.ic_ambulance,
                                vectorIcon = null,
                                onClick = {
                                    val intent = Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "RequestAmbulanceActivity")
                                    uiOnlyNavigate(context, intent)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Card 3: Find Nearby Police
                            QuickActionCard(
                                title = "Find\nNearby\nPolice",
                                iconResId = null,
                                vectorIcon = Icons.Outlined.LocationOn,
                                onClick = {
                                    uiOnlyNavigate(context, Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "FindNearbyPoliceActivity"))
                                },
                                modifier = Modifier.weight(1f)
                            )

                            // Card 4: Track Your Report
                            QuickActionCard(
                                title = "Track Your\nReport",
                                iconResId = null,
                                vectorIcon = Icons.Outlined.AltRoute,
                                onClick = {
                                    uiOnlyNavigate(context, Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "TrackReportActivity"))
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        // Section: Nearby Emergency Services Title Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Shield,
                                    contentDescription = "Shield Icon",
                                    tint = Color(0xFF0F172A),
                                    modifier = Modifier.size(18.dp)
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Text(
                                    text = "Nearby Emergency Services",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                            }

                            IconButton(
                                onClick = {
                                    Toast.makeText(context, "Refreshing nearby services...", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "Refresh",
                                    tint = Color(0xFF0F172A),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Nearby Emergency Services Cards Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // District Police Office Card
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                ) {
                                    Spacer(modifier = Modifier.height(40.dp)) // Photo placeholder space

                                    Text(
                                        text = "District Police Office",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A)
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF16A34A))
                                        )

                                        Spacer(modifier = Modifier.width(4.dp))

                                        Text(
                                            text = "2.1 km away",
                                            fontSize = 11.sp,
                                            color = Color(0xFF64748B)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Button(
                                        onClick = {
                                            uiOnlyNavigate(context, Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "MapActivity"))
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF0F172A),
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(vertical = 6.dp),
                                        modifier = Modifier.fillMaxWidth().height(36.dp)
                                    ) {
                                        Text("Get Directions >", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // Nearby Ambulance Card
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                ) {
                                    Spacer(modifier = Modifier.height(40.dp)) // Photo placeholder space

                                    Text(
                                        text = "Nearby Ambulance",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A)
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF16A34A))
                                        )

                                        Spacer(modifier = Modifier.width(4.dp))

                                        Text(
                                            text = "1.8 km away",
                                            fontSize = 11.sp,
                                            color = Color(0xFF64748B)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Button(
                                        onClick = {
                                            val intent = Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "RequestAmbulanceActivity")
                                            uiOnlyNavigate(context, intent)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFD31B39),
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(vertical = 6.dp),
                                        modifier = Modifier.fillMaxWidth().height(36.dp)
                                    ) {
                                        Text("Request Now >", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Your Safety Our Priority Banner Box
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xFF1E293B)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Shield,
                                            contentDescription = "Shield",
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column {
                                        Text(
                                            text = "Your Safety\nOur Priority",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            lineHeight = 17.sp
                                        )

                                        Spacer(modifier = Modifier.height(2.dp))

                                        Text(
                                            text = "Together for a safer community.",
                                            fontSize = 11.sp,
                                            color = Color(0xFF94A3B8)
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        uiOnlyNavigate(context, Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "SupportActivity"))
                                    },
                                    shape = RoundedCornerShape(20.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = Color(0xFF0F172A)
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Text("Learn More >", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionCard(
    title: String,
    iconResId: Int?,
    vectorIcon: ImageVector?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(115.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFFF1F2)),
                contentAlignment = Alignment.Center
            ) {
                if (iconResId != null) {
                    Image(
                        painter = painterResource(id = iconResId),
                        contentDescription = title,
                        modifier = Modifier.size(22.dp)
                    )
                } else if (vectorIcon != null) {
                    Icon(
                        imageVector = vectorIcon,
                        contentDescription = title,
                        tint = Color(0xFFD31B39),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun DashboardBottomNavBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp,
        modifier = Modifier.height(64.dp)
    ) {
        val items = listOf(
            Triple("Home", Icons.Outlined.Home, Icons.Filled.Home),
            Triple("My Reports", Icons.Outlined.Description, Icons.Filled.Description),
            Triple("Map", Icons.Outlined.LocationOn, Icons.Filled.LocationOn),
            Triple("Support", Icons.Outlined.SupportAgent, Icons.Filled.SupportAgent),
            Triple("Settings", Icons.Outlined.Settings, Icons.Filled.Settings)
        )

        items.forEachIndexed { index, (label, unselectedIcon, selectedIcon) ->
            NavigationBarItem(
                selected = selectedTab == index,
                onClick = { onTabSelected(index) },
                icon = {
                    Icon(
                        imageVector = if (selectedTab == index) selectedIcon else unselectedIcon,
                        contentDescription = label,
                        tint = if (selectedTab == index) Color(0xFFD31B39) else Color(0xFF64748B),
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                        color = if (selectedTab == index) Color(0xFFD31B39) else Color(0xFF64748B)
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    ResQTheme {
        DashboardScreen(
            )
    }
}


private data class EmergencyServiceItem(
    val id: String = "",
    val title: String = "",
    val distanceKm: Double = 0.0,
    val type: String = "Police",
    val actionText: String = "Get Directions"
)

private data class DashboardModel(
    val userName: String = "Aarav Shrestha",
    val userRole: String = "Citizen",
    val userEmail: String = "aarav@resq.app",
    val notificationCount: Int = 3,
    val emergencyPhone: String = "100",
    val nearbyServices: List<EmergencyServiceItem> = listOf(
        EmergencyServiceItem("1", "Tourist Police Circle Thamel", 0.9, "Police", "Get Directions"),
        EmergencyServiceItem("2", "Bir Hospital Trauma Center", 1.8, "Hospital", "Request Ambulance")
    )
)

private class UiOnlyDashboardController {
    fun observeDashboardData(roleHint: String? = null, callback: (Boolean, DashboardModel, String) -> Unit) {
        callback(true, DashboardModel(userRole = roleHint ?: "Citizen"), "Preview loaded")
    }
    fun signOut() {}
}


private fun uiOnlyNavigate(context: android.content.Context, intent: Intent) {
    val target = intent.getStringExtra("UI_TARGET") ?: "Next Screen"
    android.widget.Toast.makeText(context, "UI Preview -> $target", android.widget.Toast.LENGTH_SHORT).show()
}
