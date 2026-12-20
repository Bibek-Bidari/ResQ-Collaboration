package com.example.resq.view

import android.content.Intent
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

class PoliceAssignmentsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ResqScreenBg
                ) {
                    PoliceAssignmentsScreen()
                }
            }
        }
    }
}

@Composable
fun PoliceAssignmentsScreen() {
    val context = LocalContext.current
    val viewModel: UiOnlyPoliceAssignmentsController? = remember { UiOnlyPoliceAssignmentsController() }
    var assignmentsModel by remember { mutableStateOf(PoliceAssignmentsModel()) }
    var selectedTab by remember { mutableStateOf("All") }
    var selectedId by remember { mutableStateOf("") }
    var progressNoteInput by remember { mutableStateOf("") }

    LaunchedEffect(viewModel) {
        viewModel?.getAssignments { ok, model, _ ->
            if (ok) {
                assignmentsModel = model
                if (selectedId.isBlank()) {
                    selectedId = model.assignments.firstOrNull()?.assignmentId.orEmpty()
                }
            }
        }
    }

    val assignments = assignmentsModel.assignments
    val pendingCount = assignmentsModel.pendingCount
    val activeCount = assignmentsModel.activeCount
    val doneCount = assignmentsModel.doneCount

    val filtered = remember(assignments, selectedTab) {
        when (selectedTab) {
            "Pending" -> assignments.filter { it.status == "PENDING" }
            "Active" -> assignments.filter { it.status == "ACCEPTED" || it.status == "ON THE WAY" || it.status == "ARRIVED" }
            "Done" -> assignments.filter { it.status == "RESOLVED" }
            else -> assignments.toList()
        }
    }

    val currentItem = filtered.find { it.assignmentId == selectedId } ?: filtered.firstOrNull()

    Scaffold(
        bottomBar = { PoliceBottomNavBar(selectedTab = 1) }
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
                    userName = "SI Bikram Thapa",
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
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Assignments",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ResqDarkNavy
                                )
                                Text(
                                    text = "Assigned emergency dispatches & response updates",
                                    fontSize = 12.sp,
                                    color = ResqTextMuted
                                )
                            }
                            ResqStatusChip(
                                text = "● LIVE",
                                bgColor = ResqSuccessGreenBg,
                                textColor = ResqSuccessGreen
                            )
                        }

                        // Filter Pills: All / Pending / Active / Done
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(CircleShape)
                                .background(ResqLightSlateBg)
                                .padding(4.dp)
                        ) {
                            listOf(
                                "All" to "All (${assignments.size})",
                                "Pending" to "Pending ($pendingCount)",
                                "Active" to "Active ($activeCount)",
                                "Done" to "Done ($doneCount)"
                            ).forEach { (key, lbl) ->
                                val active = selectedTab == key
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CircleShape)
                                        .background(if (active) ResqDarkNavy else Color.Transparent)
                                        .clickable { selectedTab = key }
                                        .padding(vertical = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = lbl,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color.White else ResqDarkNavy
                                    )
                                }
                            }
                        }

                        filtered.forEach { item ->
                            val isSelected = item.assignmentId == currentItem?.assignmentId
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedId = item.assignmentId },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) Color(0xFFFFFDFD) else Color.White
                                ),
                                border = BorderStroke(
                                    width = if (isSelected) 1.6.dp else 1.dp,
                                    color = if (isSelected) ResqRedAccent else ResqBorderColor
                                )
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${item.assignmentId} · ${item.timeAgo}",
                                            fontSize = 12.sp,
                                            color = ResqTextMuted,
                                            fontWeight = FontWeight.Bold
                                        )
                                        ResqStatusChip(
                                            text = item.severity,
                                            bgColor = ResqWarningAmberBg,
                                            textColor = ResqWarningAmber
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = item.title,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ResqDarkNavy
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.description,
                                        fontSize = 12.sp,
                                        color = ResqTextMuted
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ResqStatusChip(
                                            text = item.status,
                                            bgColor = when (item.status) {
                                                "RESOLVED" -> ResqSuccessGreenBg
                                                "PENDING" -> ResqSoftRedBg
                                                else -> Color(0xFFDBEAFE)
                                            },
                                            textColor = when (item.status) {
                                                "RESOLVED" -> ResqSuccessGreen
                                                "PENDING" -> ResqRedAccent
                                                else -> Color(0xFF1E40AF)
                                            }
                                        )
                                        Text(
                                            text = "${item.distanceKm} · ${item.etaText}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ResqRedAccent
                                        )
                                    }
                                }
                            }
                        }

                        // Response Action Panel
                        currentItem?.let { target ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, ResqBorderColor),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = "Response Action: ${target.assignmentId}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ResqDarkNavy
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFF8FAFC),
                                        border = BorderStroke(1.dp, ResqBorderColor),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = "Citizen: ${target.citizenName} (${target.citizenPhone})",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = ResqDarkNavy
                                            )
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = "Location: ${target.coordinatesText}",
                                                fontSize = 12.sp,
                                                color = ResqTextMuted
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "UPDATE RESPONSE STATUS",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ResqTextMuted
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                viewModel?.updateResponseStatus(target.assignmentId, "ON THE WAY") { _, msg ->
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                    viewModel.getAssignments { ok, m, _ -> if (ok) assignmentsModel = m }
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, ResqDarkNavy),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = if (target.status == "ON THE WAY") Color(0xFFEFF6FF) else Color.White
                                            ),
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("On the Way", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ResqDarkNavy)
                                        }

                                        Button(
                                            onClick = {
                                                viewModel?.updateResponseStatus(target.assignmentId, "ARRIVED") { _, msg ->
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                    viewModel.getAssignments { ok, m, _ -> if (ok) assignmentsModel = m }
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ResqDarkNavy),
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Mark Arrived", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }

                                        Button(
                                            onClick = {
                                                viewModel?.updateResponseStatus(target.assignmentId, "RESOLVED") { _, msg ->
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                    viewModel.getAssignments { ok, m, _ -> if (ok) assignmentsModel = m }
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ResqRedAccent),
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Resolve Case", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    OutlinedTextField(
                                        value = progressNoteInput,
                                        onValueChange = { progressNoteInput = it },
                                        placeholder = { Text("Add responder progress notes for supervisor log...", fontSize = 12.sp, color = Color(0xFF94A3B8)) },
                                        minLines = 2,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                viewModel?.saveProgressNote(target.assignmentId, progressNoteInput) { ok, msg ->
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                    if (ok) {
                                                        progressNoteInput = ""
                                                        viewModel.getAssignments { s, m, _ -> if (s) assignmentsModel = m }
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = ResqDarkNavy),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                        ) {
                                            Text("Save Note", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                launchDirectGoogleMapsNavigation(
                                                    context = context,
                                                    latitude = target.latitude,
                                                    longitude = target.longitude,
                                                    label = target.location
                                                )
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                        ) {
                                            Text("Start Navigation", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ResqDarkNavy)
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
fun PoliceAssignmentsPreview() {
    ResQTheme {
        PoliceAssignmentsScreen()
    }
}


private data class PoliceQueueAssignmentItem(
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

private data class PoliceAssignmentsModel(
    val assignments: List<PoliceQueueAssignmentItem> = listOf(
        PoliceQueueAssignmentItem("#RQ-4821", "Road Accident — Thamel Marg", "Road Accident", "Thamel Marg, Kathmandu", "0.9 km", "ETA 4m", "HIGH", "PENDING", "2m ago", "Aarav Shrestha", "+977-9841-234567", "27.7154, 85.3123", "Two-wheeler collision near Thamel Chowk.", 27.7154, 85.3123),
        PoliceQueueAssignmentItem("#RQ-4818", "Theft / Crime — Lazimpat", "Theft / Crime", "Lazimpat Rd, Kathmandu", "1.3 km", "ETA 6m", "HIGH", "ON THE WAY", "11m ago", "Suman Karki", "+977-9841-220194", "27.7212, 85.3192", "Purse snatching near bus stop.", 27.7212, 85.3192)
    ),
    val pendingCount: Int = 1,
    val activeCount: Int = 1,
    val doneCount: Int = 0
)

private class UiOnlyPoliceAssignmentsController {
    private var model = PoliceAssignmentsModel()
    fun getAssignments(callback: (Boolean, PoliceAssignmentsModel, String) -> Unit) = callback(true, model, "Loaded")
    fun updateResponseStatus(id: String, newStatus: String, callback: (Boolean, String) -> Unit) {
        val list = model.assignments.map { if (it.assignmentId == id) it.copy(status = newStatus) else it }
        model = model.copy(assignments = list, pendingCount = list.count { it.status == "PENDING" }, activeCount = list.count { it.status in listOf("ACCEPTED", "ON THE WAY", "ARRIVED") }, doneCount = list.count { it.status == "RESOLVED" })
        callback(true, "Status updated to $newStatus (UI Preview)")
    }
    fun saveProgressNote(id: String, note: String, callback: (Boolean, String) -> Unit) {
        val list = model.assignments.map { if (it.assignmentId == id) it.copy(notes = note) else it }
        model = model.copy(assignments = list)
        callback(true, "Progress note saved (UI Preview)")
    }
}


private fun uiOnlyNavigate(context: android.content.Context, intent: Intent) {
    val target = intent.getStringExtra("UI_TARGET") ?: "Next Screen"
    android.widget.Toast.makeText(context, "UI Preview -> $target", android.widget.Toast.LENGTH_SHORT).show()
}
