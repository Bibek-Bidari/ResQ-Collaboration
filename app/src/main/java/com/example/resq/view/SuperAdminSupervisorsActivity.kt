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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.PersonAdd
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
import com.example.resq.model.SuperAdminSupervisorItem
import com.example.resq.model.SuperAdminSupervisorsModel
import com.example.resq.repository.SuperAdminSupervisorsRepoImpl
import com.example.resq.ui.theme.ResQTheme
import com.example.resq.viewmodel.SuperAdminSupervisorsViewModel

class SuperAdminSupervisorsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ResqScreenBg
                ) {
                    SuperAdminSupervisorsScreen()
                }
            }
        }
    }
}

@Composable
fun SuperAdminSupervisorsScreen(
    viewModel: SuperAdminSupervisorsViewModel? = if (LocalInspectionMode.current) null else remember {
        runCatching { SuperAdminSupervisorsViewModel(SuperAdminSupervisorsRepoImpl()) }.getOrNull()
    }
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var supervisorsModel by remember { mutableStateOf(SuperAdminSupervisorsModel()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf("All") }
    var detailSupervisor by remember { mutableStateOf<SuperAdminSupervisorItem?>(null) }

    LaunchedEffect(viewModel) {
        viewModel?.getSupervisors { ok, model, _ ->
            if (ok) supervisorsModel = model
        }
    }

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel?.getSupervisors { ok, model, _ ->
                    if (ok) supervisorsModel = model
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val supervisors = supervisorsModel.supervisors
    val activeCount = supervisorsModel.activeCount
    val inactiveCount = supervisorsModel.inactiveCount

    val filtered = remember(supervisors, searchQuery, selectedTab) {
        supervisors.filter { sup ->
            val matchesTab = when (selectedTab) {
                "Active" -> sup.isActive
                "Inactive" -> !sup.isActive
                else -> true
            }
            val matchesSearch = searchQuery.isBlank() ||
                sup.fullName.contains(searchQuery, ignoreCase = true) ||
                sup.supervisorCode.contains(searchQuery, ignoreCase = true) ||
                sup.station.contains(searchQuery, ignoreCase = true)
            matchesTab && matchesSearch
        }
    }

    Scaffold(
        bottomBar = { SuperAdminBottomNavBar(selectedTab = 1) }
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Supervisors",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ResqDarkNavy
                                )
                                Text(
                                    text = "Manage active and inactive supervisors",
                                    fontSize = 12.sp,
                                    color = ResqTextMuted
                                )
                            }
                            Button(
                                onClick = {
                                    context.startActivity(Intent(context, SuperAdminInviteActivity::class.java))
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ResqRedAccent,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Invite", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search by name, ID, or station...", fontSize = 13.sp, color = ResqTextMuted) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = ResqTextMuted) },
                            singleLine = true,
                            shape = CircleShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = ResqLightSlateBg,
                                unfocusedContainerColor = ResqLightSlateBg,
                                focusedBorderColor = ResqDarkNavy,
                                unfocusedBorderColor = ResqBorderColor
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Filter Tabs
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(CircleShape)
                                .background(ResqLightSlateBg)
                                .padding(4.dp)
                        ) {
                            listOf(
                                "All" to "All (${supervisors.size})",
                                "Active" to "Active ($activeCount)",
                                "Inactive" to "Inactive ($inactiveCount)"
                            ).forEach { (key, lbl) ->
                                val active = selectedTab == key
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CircleShape)
                                        .background(if (active) ResqDarkNavy else Color.Transparent)
                                        .clickable { selectedTab = key }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = lbl,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color.White else ResqDarkNavy
                                    )
                                }
                            }
                        }

                        // Supervisor List Cards
                        if (filtered.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, ResqBorderColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No supervisors found in this filter.",
                                    fontSize = 12.sp,
                                    color = ResqTextMuted,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                        filtered.forEach { sup ->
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
                                        .padding(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            sup.isActive && sup.initials == "BA" -> ResqDarkNavy
                                                            sup.isActive -> Color(0xFFDBEAFE)
                                                            else -> Color(0xFFE2E8F0)
                                                        }
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = sup.initials,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (sup.isActive && sup.initials == "BA") Color.White else ResqDarkNavy
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = sup.fullName,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ResqDarkNavy
                                                )
                                                Text(
                                                    text = sup.supervisorCode,
                                                    fontSize = 12.sp,
                                                    color = ResqTextMuted
                                                )
                                            }
                                        }
                                        ResqStatusChip(
                                            text = if (sup.isActive) "Active" else "Inactive",
                                            bgColor = if (sup.isActive) ResqSuccessGreenBg else Color(0xFFE2E8F0),
                                            textColor = if (sup.isActive) ResqSuccessGreen else ResqTextMuted
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(text = sup.email, fontSize = 12.sp, color = ResqTextMuted)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(text = sup.station, fontSize = 12.sp, color = ResqDarkNavy, fontWeight = FontWeight.Medium)

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { detailSupervisor = sup },
                                            shape = CircleShape,
                                            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(38.dp)
                                        ) {
                                            Text("View Details", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ResqDarkNavy)
                                        }

                                        Button(
                                            onClick = {
                                                viewModel?.toggleSupervisorStatus(sup.id) { _, msg ->
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                    viewModel.getSupervisors { ok, model, _ -> if (ok) supervisorsModel = model }
                                                }
                                            },
                                            shape = CircleShape,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (sup.isActive) ResqSoftRedBg else ResqSuccessGreenBg,
                                                contentColor = if (sup.isActive) ResqRedAccent else ResqSuccessGreen
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(38.dp)
                                        ) {
                                            Text(
                                                text = if (sup.isActive) "Deactivate" else "Activate",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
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

    detailSupervisor?.let { sup ->
        AlertDialog(
            onDismissRequest = { detailSupervisor = null },
            title = { Text(sup.fullName, fontWeight = FontWeight.Bold, color = ResqDarkNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Supervisor ID: ${sup.supervisorCode}")
                    Text("Status: ${if (sup.isActive) "Active" else "Inactive"}")
                    Text("Email: ${sup.email}")
                    Text("Phone: ${sup.phone}")
                    Text("Station: ${sup.station}")
                    Text("Jurisdiction: ${sup.jurisdiction}")
                }
            },
            confirmButton = {
                Button(
                    onClick = { detailSupervisor = null },
                    colors = ButtonDefaults.buttonColors(containerColor = ResqDarkNavy)
                ) {
                    Text("Close")
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SuperAdminSupervisorsPreview() {
    ResQTheme {
        SuperAdminSupervisorsScreen(viewModel = null)
    }
}
