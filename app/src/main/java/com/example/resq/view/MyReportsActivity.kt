package com.example.resq.view
import android.widget.Toast
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SupportAgent

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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

class MyReportsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF1F5F9)
                ) {
                    MyReportsScreen()
                }
            }
        }
    }
}

@Composable
fun MyReportsScreen() {
    val context = LocalContext.current
    val viewModel: UiOnlyMyReportsController? = remember { UiOnlyMyReportsController() }
    var myReportsData by remember { mutableStateOf(MyReportsModel()) }
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedSummaryReport by remember { mutableStateOf<CitizenReportItem?>(null) }

    LaunchedEffect(viewModel) {
        viewModel?.getMyReports { ok, model, _ ->
            if (ok) myReportsData = model
        }
    }

    val reports = myReportsData.reports
    val activeCount = myReportsData.activeCount
    val resolvedCount = myReportsData.resolvedCount
    val filteredReports = remember(reports.size, selectedFilter) {
        when (selectedFilter) {
            "Active" -> reports.filter { it.isActive }
            "Resolved" -> reports.filter { !it.isActive }
            else -> reports.toList()
        }
    }

    Scaffold(
        topBar = {
            ResqDarkNavyTopBar(
                title = "My Reports",
                subtitle = "CITIZEN ACTIVITY",
                trailingContent = {
                    Button(
                        onClick = {
                            uiOnlyNavigate(context, Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "ReportIncidentActivity"))
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ResqRedAccent,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "New Report",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "New Report",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        },
        bottomBar = {
            DashboardBottomNavBar(
                selectedTab = 1,
                onTabSelected = { tabIndex ->
                    navigateCitizenTab(context, currentTab = 1, targetTab = tabIndex)
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFEFF3F9))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // Segmented Filter Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = listOf(
                    "All" to "All (${reports.size})",
                    "Active" to "Active ($activeCount)",
                    "Resolved" to "Resolved ($resolvedCount)"
                )
                tabs.forEach { (key, label) ->
                    val isSelected = selectedFilter == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (isSelected) ResqDarkNavy else Color.Transparent)
                            .clickable { selectedFilter = key }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else ResqDarkNavy
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredReports, key = { it.reportId }) { item ->
                    val isActive = item.isActive
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (isActive) {
                                    uiOnlyNavigate(context, 
                                        Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "TrackReportActivity").apply {
                                            putExtra("REPORT_ID", item.reportId)
                                        }
                                    )
                                } else {
                                    selectedSummaryReport = item
                                }
                            },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isActive) Color(0xFFFFFBFB) else Color.White
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isActive) Color(0xFFFECDD3) else ResqBorderColor
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                                    text = item.reportId,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = ResqTextMuted
                                )
                                ResqStatusChip(
                                    text = item.status,
                                    bgColor = if (isActive) ResqWarningAmberBg else ResqSuccessGreenBg,
                                    textColor = if (isActive) ResqWarningAmber else ResqSuccessGreen
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = item.title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = ResqDarkNavy
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = item.summaryText,
                                fontSize = 12.sp,
                                color = ResqTextMuted
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.reportedAt,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ResqDarkNavy
                                )
                                Text(
                                    text = if (isActive) "Track Live >" else "View Summary >",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) ResqRedAccent else ResqDarkNavy
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedSummaryReport?.let { summary ->
        AlertDialog(
            onDismissRequest = { selectedSummaryReport = null },
            title = {
                Text("${summary.reportId} · ${summary.status}", fontWeight = FontWeight.Bold, color = ResqDarkNavy)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(summary.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = ResqDarkNavy)
                    Text("Reported: ${summary.reportedAt}", fontSize = 12.sp, color = ResqTextMuted)
                    Text("Unit: ${summary.assignedOfficer}", fontSize = 12.sp, color = ResqTextMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(summary.description.ifBlank { summary.summaryText }, fontSize = 13.sp, color = ResqDarkNavy)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedSummaryReport = null
                        uiOnlyNavigate(context, 
                            Intent("com.example.resq.UI_PREVIEW").putExtra("UI_TARGET", "TrackReportActivity").apply {
                                putExtra("REPORT_ID", summary.reportId)
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ResqDarkNavy)
                ) {
                    Text("Open Timeline")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedSummaryReport = null }) { Text("Close") }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MyReportsScreenPreview() {
    ResQTheme {
        MyReportsScreen()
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
                colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent)
            )
        }
    }
}

private data class CitizenReportItem(
    val reportId: String,
    val title: String,
    val category: String,
    val location: String,
    val status: String,
    val isActive: Boolean,
    val assignedOfficer: String,
    val officerUnit: String,
    val officerPhone: String,
    val etaText: String,
    val distanceKm: String,
    val reportedAt: String,
    val summaryText: String,
    val description: String = "",
    val evidenceAttached: Boolean = false
)

private data class MyReportsModel(
    val reports: List<CitizenReportItem> = listOf(
        CitizenReportItem("#RQ-4821", "Road Accident — Thamel Marg", "Road Accident", "Thamel Marg, Kathmandu", "Officer En Route", true, "SI Bikram Thapa", "Unit Ktm-04", "100", "ETA 4 mins", "0.9 km", "Today, 10:42 AM", "Assigned · ETA 4 mins", "Two-wheeler collision near chowk."),
        CitizenReportItem("#RQ-4790", "Ambulance Request — Durbar Marg", "Road Accident", "Durbar Marg, Kathmandu", "Resolved", false, "Bir Hospital ALS Unit", "EMS Unit 02", "102", "Completed", "1.8 km", "Nov 28, 04:15 PM", "Transported safely", "Medical support completed.")
    ),
    val allCount: Int = 2,
    val activeCount: Int = 1,
    val resolvedCount: Int = 1
)

private class UiOnlyMyReportsController {
    fun getMyReports(callback: (Boolean, MyReportsModel, String) -> Unit) {
        callback(true, MyReportsModel(), "Preview loaded")
    }
}


private fun uiOnlyNavigate(context: android.content.Context, intent: Intent) {
    val target = intent.getStringExtra("UI_TARGET") ?: "Next Screen"
    android.widget.Toast.makeText(context, "UI Preview -> $target", android.widget.Toast.LENGTH_SHORT).show()
}
