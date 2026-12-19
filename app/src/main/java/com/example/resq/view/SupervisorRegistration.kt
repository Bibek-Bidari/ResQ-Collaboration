package com.example.resq.view
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline

import android.content.Intent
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.R
import com.example.resq.ui.theme.ResQTheme

class SupervisorRegistration : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefillEmail = intent?.getStringExtra("INVITE_EMAIL").orEmpty()
        val prefillCode = intent?.getStringExtra("INVITE_CODE").orEmpty()
        setContent {
            ResQTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ResqLightSlateBg
                ) {
                    SupervisorRegistrationWizardScreen(
                        initialEmail = prefillEmail,
                        initialCode = prefillCode,
                        onBackClick = { finish() }
                    )
                }
            }
        }
    }
}

@Composable
fun SupervisorRegistrationWizardScreen(
    initialEmail: String = "",
    initialCode: String = "",
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val viewModel: UiOnlySupervisorRegController? = remember { UiOnlySupervisorRegController() }
    var currentStep by remember { mutableIntStateOf(1) } // 1=Invitation, 2=Details, 3=Security

    // Step 1
    var officialEmail by remember { mutableStateOf(initialEmail) }
    var invitationCode by remember { mutableStateOf(initialCode) }

    // Step 2
    var fullName by remember { mutableStateOf("Bibek Adhikari") }
    var phoneNumber by remember { mutableStateOf("9851144210") }
    var designation by remember { mutableStateOf("Senior Supervisor") }
    var department by remember { mutableStateOf("Kathmandu Metropolitan HQ") }

    // Step 3
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmVisible by remember { mutableStateOf(false) }
    var agreedToTerms by remember { mutableStateOf(true) }
    var isCreating by remember { mutableStateOf(false) }

    val hasLen12 = password.length >= 12
    val hasMixedCase = password.any { it.isUpperCase() } && password.any { it.isLowerCase() }
    val hasDigit = password.any { it.isDigit() }
    val hasSpecial = password.any { !it.isLetterOrDigit() }
    val strengthCount = listOf(hasLen12, hasMixedCase, hasDigit, hasSpecial).count { it }
    val strengthLabel = when {
        strengthCount >= 4 -> "Strong"
        strengthCount >= 2 -> "Fair"
        else -> "Weak"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ResqScreenBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Top Banner + Floating Back Button
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = R.drawable.police_banner),
                    contentDescription = "Police Banner",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(start = 16.dp, top = 12.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (currentStep > 1) currentStep -= 1 else onBackClick()
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .shadow(4.dp, CircleShape)
                            .background(Color.White, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ResqDarkNavy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Main Content Card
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
                    // Header Shield + Title
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ResqDarkNavy),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Shield",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Supervisor Registration",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ResqDarkNavy
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Secure your administrative access to ResQ",
                                fontSize = 12.sp,
                                color = ResqTextMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // 3-Step Indicator Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            1 to "1 · Invitation",
                            2 to "2 · Details",
                            3 to "3 · Security"
                        ).forEach { (stepNum, label) ->
                            val isActive = currentStep == stepNum
                            val isCompleted = currentStep > stepNum
                            Column(modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(
                                            when {
                                                isActive -> ResqRedAccent
                                                isCompleted -> ResqDarkNavy
                                                else -> Color(0xFFE2E8F0)
                                            }
                                        )
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isActive || isCompleted) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isActive) ResqRedAccent else if (isCompleted) ResqDarkNavy else ResqTextMuted
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    when (currentStep) {
                        1 -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Verify Your\nInvitation",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ResqDarkNavy,
                                    lineHeight = 22.sp
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = ResqDarkNavy
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Lock,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "INVITATION ONLY",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            SupervisorFieldLabel("Official Email Address")
                            OutlinedTextField(
                                value = officialEmail,
                                onValueChange = { officialEmail = it },
                                placeholder = { Text("name@police.gov.np", color = Color(0xFF94A3B8)) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Email, contentDescription = null, tint = ResqTextMuted)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            SupervisorFieldLabel("Unique Invitation Code")
                            OutlinedTextField(
                                value = invitationCode,
                                onValueChange = { invitationCode = it.uppercase() },
                                placeholder = { Text("RSQ-XXXX-XXXX", color = Color(0xFF94A3B8)) },
                                leadingIcon = {
                                    Icon(Icons.Default.VpnKey, contentDescription = null, tint = ResqRedAccent)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            Button(
                                onClick = {
                                    viewModel?.verifyInvitation(officialEmail, invitationCode) { ok, msg ->
                                        if (ok) {
                                            currentStep = 2
                                        } else {
                                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                        }
                                    } ?: run { currentStep = 2 }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ResqRedAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) {
                                Text("Verify Invitation", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ResqLightSlateBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Outlined.Info, contentDescription = null, tint = ResqDarkNavy, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Only authorized invitations issued by ResQ Super Admin are accepted.",
                                        fontSize = 12.sp,
                                        color = ResqTextMuted,
                                        lineHeight = 16.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = ResqDarkNavy),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(ResqRedAccent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Restricted Administrative Access",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Your account can only be created using a valid invitation from an authorized ResQ Super Admin.",
                                            fontSize = 12.sp,
                                            color = Color(0xFFCBD5E1),
                                            lineHeight = 17.sp
                                        )
                                    }
                                }
                            }
                        }

                        2 -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Personal\nInformation",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ResqDarkNavy,
                                    lineHeight = 22.sp
                                )
                                ResqStatusChip(
                                    text = "✓ INVITATION VERIFIED",
                                    bgColor = ResqSuccessGreenBg,
                                    textColor = ResqSuccessGreen
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            SupervisorFieldLabel("Full Legal Name")
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null, tint = ResqTextMuted) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            SupervisorFieldLabel("Phone Number")
                            OutlinedTextField(
                                value = phoneNumber,
                                onValueChange = { phoneNumber = it },
                                leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null, tint = ResqTextMuted) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            SupervisorFieldLabel("Official Designation")
                            OutlinedTextField(
                                value = designation,
                                onValueChange = { designation = it },
                                leadingIcon = { Icon(Icons.Outlined.WorkOutline, contentDescription = null, tint = ResqTextMuted) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            SupervisorFieldLabel("Office / Department")
                            OutlinedTextField(
                                value = department,
                                onValueChange = { department = it },
                                leadingIcon = { Icon(Icons.Outlined.Apartment, contentDescription = null, tint = ResqTextMuted) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ResqLightSlateBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Outlined.Info, contentDescription = null, tint = ResqDarkNavy, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Enter your details exactly as they appear in your official records.",
                                        fontSize = 12.sp,
                                        color = ResqTextMuted
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    if (fullName.isBlank() || phoneNumber.isBlank() || designation.isBlank() || department.isBlank()) {
                                        Toast.makeText(context, "Please complete all required details", Toast.LENGTH_SHORT).show()
                                    } else {
                                        currentStep = 3
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ResqRedAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) {
                                Text("Continue to Security", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            TextButton(onClick = { currentStep = 1 }) {
                                Text(
                                    text = "← Back to invitation",
                                    color = ResqDarkNavy,
                                    fontWeight = FontWeight.SemiBold,
                                    textDecoration = TextDecoration.Underline
                                )
                            }
                        }

                        3 -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Account Security",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ResqDarkNavy
                                )
                                ResqStatusChip(
                                    text = "FINAL STEP",
                                    bgColor = ResqLightSlateBg,
                                    textColor = ResqDarkNavy
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            SupervisorFieldLabel("Create Password")
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                placeholder = { Text("Create a strong password", color = Color(0xFF94A3B8)) },
                                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = ResqTextMuted) },
                                trailingIcon = {
                                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                        Icon(
                                            imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = "Toggle password",
                                            tint = ResqTextMuted
                                        )
                                    }
                                },
                                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Strength Bar
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                repeat(4) { barIdx ->
                                    val filled = barIdx < strengthCount
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(if (filled) Color(0xFF15803D) else Color(0xFFE2E8F0))
                                    )
                                }
                                Text(
                                    text = strengthLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (strengthCount >= 4) ResqSuccessGreen else ResqTextMuted
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Checklist 2x2
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    PasswordRuleCheck("12+ characters", hasLen12, Modifier.weight(1f))
                                    PasswordRuleCheck("Upper & lower case", hasMixedCase, Modifier.weight(1f))
                                }
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    PasswordRuleCheck("At least one number", hasDigit, Modifier.weight(1f))
                                    PasswordRuleCheck("A special symbol", hasSpecial, Modifier.weight(1f))
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            SupervisorFieldLabel("Confirm Password")
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                placeholder = { Text("Confirm your password", color = Color(0xFF94A3B8)) },
                                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = ResqTextMuted) },
                                trailingIcon = {
                                    IconButton(onClick = { isConfirmVisible = !isConfirmVisible }) {
                                        Icon(
                                            imageVector = if (isConfirmVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = "Toggle confirm password",
                                            tint = ResqTextMuted
                                        )
                                    }
                                },
                                visualTransformation = if (isConfirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ResqLightSlateBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(ResqDarkNavy),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Two-Factor Authentication",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ResqDarkNavy
                                        )
                                        Text(
                                            text = "Add an additional layer of protection to your administrative account.",
                                            fontSize = 11.sp,
                                            color = ResqTextMuted,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = agreedToTerms,
                                    onCheckedChange = { agreedToTerms = it },
                                    colors = CheckboxDefaults.colors(checkedColor = ResqRedAccent)
                                )
                                Text(
                                    text = buildAnnotatedString {
                                        append("I agree to the ")
                                        withStyle(SpanStyle(color = ResqRedAccent, textDecoration = TextDecoration.Underline)) {
                                            append("Terms & Conditions")
                                        }
                                        append(" and ")
                                        withStyle(SpanStyle(color = ResqRedAccent, textDecoration = TextDecoration.Underline)) {
                                            append("Privacy Policy")
                                        }
                                    },
                                    fontSize = 12.sp,
                                    color = ResqDarkNavy
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    if (isCreating) return@Button
                                    when {
                                        password.length < 6 -> {
                                            Toast.makeText(context, "Password must satisfy security rules", Toast.LENGTH_SHORT).show()
                                        }
                                        password != confirmPassword -> {
                                            Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
                                        }
                                        !agreedToTerms -> {
                                            Toast.makeText(context, "Please accept Terms & Conditions", Toast.LENGTH_SHORT).show()
                                        }
                                        else -> {
                                            isCreating = true
                                            val model = SupervisorRegistrationModel(
                                                officialEmail = officialEmail.trim(),
                                                invitationCode = invitationCode.trim(),
                                                fullName = fullName.trim(),
                                                phoneNumber = phoneNumber.trim(),
                                                designation = designation.trim(),
                                                department = department.trim(),
                                                password = password,
                                                agreedToTerms = agreedToTerms
                                            )
                                            viewModel?.registerSupervisor(model) { ok, msg ->
                                                isCreating = false
                                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                                if (ok) navigateToLoginScreen(context)
                                            } ?: run { isCreating = false }
                                        }
                                    }
                                },
                                enabled = !isCreating,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ResqRedAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) {
                                Text(if (isCreating) "Creating..." else "Create Supervisor Account", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Already have an account? ",
                            fontSize = 12.sp,
                            color = ResqTextMuted
                        )
                        Text(
                            text = "Log In",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ResqRedAccent,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier.clickable { navigateToLoginScreen(context) }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.VerifiedUser,
                            contentDescription = null,
                            tint = ResqTextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Protected by ResQ Secure Authentication",
                            fontSize = 11.sp,
                            color = ResqTextMuted
                        )
                    }
                }
            }

            Image(
                painter = painterResource(id = R.drawable.footer_banner),
                contentDescription = "Footer Banner",
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            )
        }
    }
}

@Composable
private fun SupervisorFieldLabel(label: String) {
    Text(
        text = label,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF1E293B),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
    )
}

@Composable
private fun PasswordRuleCheck(text: String, met: Boolean, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (met) Icons.Default.Check else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (met) ResqSuccessGreen else ResqTextMuted,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            fontSize = 11.sp,
            color = if (met) ResqDarkNavy else ResqTextMuted
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SupervisorRegistrationPreview() {
    ResQTheme {
        SupervisorRegistrationWizardScreen()
    }
}


private fun isValidEmailFormat(email: String): Boolean =
    Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(email.trim())

private fun navigateToLoginScreen(context: android.content.Context) {
    Toast.makeText(context, "UI Preview: Returning to Login Screen", Toast.LENGTH_SHORT).show()
    (context as? ComponentActivity)?.finish()
}

@Composable
private fun AuthFeedbackBanner(
    message: String,
    isError: Boolean,
    modifier: Modifier = Modifier
) {
    val containerColor = if (isError) Color(0xFFFFF1F2) else Color(0xFFF0FDF4)
    val borderColor = if (isError) Color(0xFFFECDD3) else Color(0xFFBBF7D0)
    val contentColor = if (isError) Color(0xFFB91C1C) else Color(0xFF15803D)
    val icon = if (isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = message, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = contentColor, lineHeight = 16.sp)
    }
}

private data class SupervisorRegistrationModel(
    var uid: String = "",
    val officialEmail: String = "",
    val invitationCode: String = "",
    val fullName: String = "",
    val phoneNumber: String = "",
    val designation: String = "Senior Supervisor",
    val department: String = "Kathmandu Metropolitan HQ",
    val password: String = "",
    val agreedToTerms: Boolean = true,
    val role: String = "Supervisor",
    val isVerified: Boolean = true
)

private class UiOnlySupervisorRegController {
    fun verifyInvitation(email: String, code: String, callback: (Boolean, String) -> Unit) {
        if (email.isBlank() || code.isBlank()) callback(false, "Please enter official email and invite code")
        else callback(true, "Invitation verified (UI Preview)")
    }
    fun registerSupervisor(model: SupervisorRegistrationModel, callback: (Boolean, String) -> Unit) {
        callback(true, "Supervisor Registered! (UI Preview)")
    }
}


private fun uiOnlyNavigate(context: android.content.Context, intent: Intent) {
    val target = intent.getStringExtra("UI_TARGET") ?: "Next Screen"
    android.widget.Toast.makeText(context, "UI Preview -> $target", android.widget.Toast.LENGTH_SHORT).show()
}
