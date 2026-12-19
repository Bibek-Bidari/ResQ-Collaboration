package com.example.resq.view
import android.widget.Toast
import android.content.Intent

import android.app.DatePickerDialog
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
import com.example.resq.ui.theme.ResQTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class SuperAdminHistoryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ResqScreenBg
                ) {
                    SuperAdminHistoryScreen()
                }
            }
        }
    }
}

@Composable
fun SuperAdminHistoryScreen() {
    val context = LocalContext.current
    val viewModel: UiOnlySuperAdminHistoryController? = remember { UiOnlySuperAdminHistoryController() }
    val lifecycleOwner = LocalLifecycleOwner.current
    var historyModel by remember { mutableStateOf(SuperAdminHistoryModel()) }
    var selectedFilter by remember { mutableStateOf("All") }
    var fromDateMillis by remember { mutableStateOf<Long?>(null) }
    var toDateMillis by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(viewModel) {
        viewModel?.getHistory { ok, model, _ ->
            if (ok) historyModel = model
        }
    }

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel?.getHistory { ok, model, _ ->
                    if (ok) historyModel = model
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val filteredItems = remember(historyModel.items, selectedFilter, fromDateMillis, toDateMillis) {
        filterSuperAdminHistory(
            items = historyModel.items,
            eventFilter = selectedFilter,
            fromMillis = fromDateMillis,
            toMillis = toDateMillis
        )
    }

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    val openDatePicker = { isFrom: Boolean ->
        val cal = Calendar.getInstance()
        val existing = if (isFrom) fromDateMillis else toDateMillis
        if (existing != null) cal.timeInMillis = existing
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val picked = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    if (isFrom) {
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    } else {
                        set(Calendar.HOUR_OF_DAY, 23)
                        set(Calendar.MINUTE, 59)
                        set(Calendar.SECOND, 59)
                        set(Calendar.MILLISECOND, 999)
                    }
                }
                if (isFrom) {
                    fromDateMillis = picked.timeInMillis
                } else {
                    toDateMillis = picked.timeInMillis
                }
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Scaffold(
        bottomBar = { SuperAdminBottomNavBar(selectedTab = 3) }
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
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "SUPERVISOR AUDIT LOG",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ResqRedAccent,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = "Account History",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ResqDarkNavy
                        )
                        Text(
                            text = "Track when supervisor accounts were invited, created, and activated with date and time.",
                            fontSize = 12.sp,
                            color = ResqTextMuted,
                            lineHeight = 17.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HistorySummaryCard(
                                count = "${historyModel.totalCreatedCount}",
                                label = "Accounts Created",
                                bg = Color(0xFFDBEAFE),
                                fg = Color(0xFF1E40AF),
                                modifier = Modifier.weight(1f)
                            )
                            HistorySummaryCard(
                                count = "${historyModel.totalInvitedCount}",
                                label = "Invitations Sent",
                                bg = ResqWarningAmberBg,
                                fg = ResqWarningAmber,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Date Range Filter (From - To)
                        Text(
                            text = "Filter by Date Range",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = ResqDarkNavy
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DateSelectorBox(
                                label = "From",
                                value = fromDateMillis?.let { dateFormatter.format(Date(it)) } ?: "Select Date",
                                onClick = { openDatePicker(true) },
                                modifier = Modifier.weight(1f)
                            )
                            DateSelectorBox(
                                label = "To",
                                value = toDateMillis?.let { dateFormatter.format(Date(it)) } ?: "Select Date",
                                onClick = { openDatePicker(false) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (fromDateMillis != null || toDateMillis != null) {
                            Text(
                                text = "Clear Date Filter",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = ResqRedAccent,
                                modifier = Modifier.clickable {
                                    fromDateMillis = null
                                    toDateMillis = null
                                }
                            )
                        }

                        // Category Filter Tabs
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(CircleShape)
                                .background(ResqLightSlateBg)
                                .padding(4.dp)
                        ) {
                            listOf("All", "Account Created", "Invited", "Activated").forEach { tab ->
                                val active = selectedFilter == tab
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CircleShape)
                                        .background(if (active) ResqDarkNavy else Color.Transparent)
                                        .clickable { selectedFilter = tab }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (tab == "Account Created") "Created" else tab,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color.White else ResqDarkNavy
                                    )
                                }
                            }
                        }

                        if (filteredItems.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, ResqBorderColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No supervisor history records found for the selected filter/date range.",
                                    fontSize = 12.sp,
                                    color = ResqTextMuted,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            filteredItems.forEach { item ->
                                val (badgeBg, badgeFg, icon) = when (item.eventType) {
                                    "INVITED" -> Triple(ResqWarningAmberBg, ResqWarningAmber, Icons.Outlined.Email)
                                    "ACTIVATED" -> Triple(ResqSuccessGreenBg, ResqSuccessGreen, Icons.Outlined.VerifiedUser)
                                    else -> Triple(Color(0xFFDBEAFE), Color(0xFF1E40AF), Icons.Outlined.PersonAdd)
                                }
                                val badgeLabel = when (item.eventType) {
                                    "INVITED" -> "INVITED"
                                    "ACTIVATED" -> "ACTIVATED"
                                    else -> "ACCOUNT CREATED"
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, ResqBorderColor),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(badgeBg),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(icon, contentDescription = null, tint = badgeFg, modifier = Modifier.size(20.dp))
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = item.title,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ResqDarkNavy,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                ResqStatusChip(
                                                    text = badgeLabel,
                                                    bgColor = badgeBg,
                                                    textColor = badgeFg
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = item.supervisorName,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = ResqDarkNavy
                                            )
                                            if (item.email.isNotBlank()) {
                                                Text(
                                                    text = item.email,
                                                    fontSize = 12.sp,
                                                    color = ResqTextMuted
                                                )
                                            }
                                            if (item.station.isNotBlank()) {
                                                Text(
                                                    text = item.station,
                                                    fontSize = 12.sp,
                                                    color = ResqTextMuted
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Schedule,
                                                    contentDescription = null,
                                                    tint = ResqRedAccent,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(5.dp))
                                                Text(
                                                    text = item.formattedDateTime,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ResqDarkNavy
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
}

@Composable
private fun HistorySummaryCard(
    count: String,
    label: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = bg
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = count, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = fg)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = fg)
        }
    }
}

@Composable
private fun DateSelectorBox(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, ResqBorderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ResqTextMuted)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ResqDarkNavy)
            }
            Icon(
                imageVector = Icons.Outlined.DateRange,
                contentDescription = "Select $label date",
                tint = ResqDarkNavy,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SuperAdminHistoryPreview() {
    ResQTheme {
        SuperAdminHistoryScreen()
    }
}


private data class SuperAdminHistoryItem(
    val id: String = "",
    val supervisorName: String = "",
    val email: String = "",
    val station: String = "",
    val eventType: String = "REGISTERED",
    val title: String = "",
    val timestamp: Long = 0L,
    val formattedDateTime: String = "",
    val isActive: Boolean = false
)

private data class SuperAdminHistoryModel(
    val items: List<SuperAdminHistoryItem> = listOf(
        SuperAdminHistoryItem("H1", "Bibek Adhikari", "bibek@resq.gov.np", "Kathmandu HQ", "REGISTERED", "Supervisor Account Created", System.currentTimeMillis() - 3_600_000L, "18 Dec 2026, 02:30 PM", true),
        SuperAdminHistoryItem("H2", "Anita Basnet", "anita@resq.gov.np", "Lalitpur DPO", "INVITED", "Invitation Sent", System.currentTimeMillis() - 86_400_000L, "17 Dec 2026, 11:00 AM", false)
    ),
    val totalCreatedCount: Int = 1,
    val totalInvitedCount: Int = 1
)

private fun filterSuperAdminHistory(
    items: List<SuperAdminHistoryItem>,
    eventFilter: String,
    fromMillis: Long?,
    toMillis: Long?
): List<SuperAdminHistoryItem> {
    return items.filter { item ->
        val matchesType = when (eventFilter) {
            "Account Created" -> item.eventType == "REGISTERED"
            "Invited" -> item.eventType == "INVITED"
            "Activated" -> item.eventType == "ACTIVATED"
            else -> true
        }
        val matchesFrom = fromMillis == null || item.timestamp >= fromMillis
        val matchesTo = toMillis == null || item.timestamp <= toMillis
        matchesType && matchesFrom && matchesTo
    }
}

private class UiOnlySuperAdminHistoryController {
    fun getHistory(callback: (Boolean, SuperAdminHistoryModel, String) -> Unit) = callback(true, SuperAdminHistoryModel(), "Loaded")
}


private fun uiOnlyNavigate(context: android.content.Context, intent: Intent) {
    val target = intent.getStringExtra("UI_TARGET") ?: "Next Screen"
    android.widget.Toast.makeText(context, "UI Preview -> $target", android.widget.Toast.LENGTH_SHORT).show()
}
