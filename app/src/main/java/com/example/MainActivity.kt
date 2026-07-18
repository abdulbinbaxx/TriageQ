package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ChatMessage
import com.example.data.model.TriageSession
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.Screen
import com.example.ui.viewmodel.TriageViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: TriageViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(BaseBackground)
                ) { innerPadding ->
                    TriageQApp(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun TriageQApp(
    viewModel: TriageViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BaseBackground)
    ) {
        // High-fidelity Cross-fade transitions on screen state changes
        AnimatedContent(
            targetState = viewModel.currentScreen,
            transitionSpec = {
                fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
            },
            label = "ScreenTransition"
        ) { screen ->
            when (screen) {
                is Screen.Splash -> SplashScreen(
                    onGetStarted = {
                        viewModel.currentUserType = "STUDENT"
                        viewModel.navigateTo(Screen.Auth)
                    },
                    onStaffPortal = {
                        viewModel.currentUserType = "STAFF"
                        viewModel.navigateTo(Screen.Auth)
                    }
                )
                is Screen.Auth -> AuthScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.navigateTo(Screen.Splash) }
                )
                is Screen.StudentChat -> StudentChatScreen(
                    viewModel = viewModel
                )
                is Screen.StudentUrgency -> StudentUrgencyScreen(
                    viewModel = viewModel
                )
                is Screen.StudentLiveQueue -> StudentLiveQueueScreen(
                    viewModel = viewModel
                )
                is Screen.StaffDashboard -> StaffDashboardScreen(
                    viewModel = viewModel
                )
                is Screen.StaffSessionLog -> StaffSessionLogScreen(
                    viewModel = viewModel
                )
            }
        }
    }
}

/* =================================================================================
   1. SPLASH / LANDING SCREEN
   ================================================================================= */
@Composable
fun SplashScreen(
    onGetStarted: () -> Unit,
    onStaffPortal: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        // App Logo & Brand Header
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Embossed Logo Box
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .neumorphicOutset(cornerRadius = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.MedicalServices,
                    contentDescription = "TriageQ Logo",
                    tint = PrimaryBlue,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "TriageQ",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1).sp
                ),
                color = PrimaryBlue
            )

            Text(
                text = "Skip the wait. Check in smart.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextLightMuted,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Center Illustration Mock Card
        NeumorphCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            cornerRadius = 28.dp
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocalActivity,
                    contentDescription = null,
                    tint = PrimaryBlue.copy(alpha = 0.5f),
                    modifier = Modifier.size(54.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Smart Campus Clinic Triage",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextDarkSlate
                )
                Text(
                    text = "A soft, safe checkout environment built for students.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextLightMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .padding(top = 4.dp)
                )
            }
        }

        // Action Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NeumorphButton(
                onClick = onGetStarted,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    tint = PrimaryBlue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "I'm a Student",
                    color = PrimaryBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            NeumorphButton(
                onClick = onStaffPortal,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Filled.AdminPanelSettings,
                    contentDescription = null,
                    tint = SecondaryGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "I'm Clinic Staff",
                    color = SecondaryGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

/* =================================================================================
   2. LOGIN / SIGNUP SCREEN
   ================================================================================= */
@Composable
fun AuthScreen(
    viewModel: TriageViewModel,
    onBack: () -> Unit
) {
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var studentId by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NeumorphIconButton(
                onClick = onBack,
                icon = Icons.Default.ArrowBack,
                contentDescription = "Back",
                size = 46.dp
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = if (viewModel.currentUserType == "STAFF") "Staff Portal" else "Student Check-In",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = TextDarkSlate
            )
        }

        // Main Auth Card
        NeumorphCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 32.dp
        ) {
            Column(
                modifier = Modifier.padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Raised/Pressed Selector Switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .neumorphicInset(cornerRadius = 24.dp)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (!isSignUp) Modifier.neumorphicOutset(cornerRadius = 20.dp) else Modifier
                            )
                            .pointerInput(Unit) { detectTapGestures { isSignUp = false } }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Login",
                            fontWeight = FontWeight.Bold,
                            color = if (!isSignUp) PrimaryBlue else TextLightMuted
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (isSignUp) Modifier.neumorphicOutset(cornerRadius = 20.dp) else Modifier
                            )
                            .pointerInput(Unit) { detectTapGestures { isSignUp = true } }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Sign Up",
                            fontWeight = FontWeight.Bold,
                            color = if (isSignUp) PrimaryBlue else TextLightMuted
                        )
                    }
                }

                // Input fields
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (isSignUp) {
                        NeumorphTextField(
                            value = name,
                            onValueChange = { name = it },
                            placeholder = "Full Name",
                            leadingIcon = Icons.Default.Person
                        )
                    }

                    NeumorphTextField(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = "University Email",
                        leadingIcon = Icons.Default.Email
                    )

                    NeumorphTextField(
                        value = studentId,
                        onValueChange = { studentId = it },
                        placeholder = if (viewModel.currentUserType == "STAFF") "Staff Access Code" else "8-Digit Student ID",
                        leadingIcon = Icons.Default.Badge
                    )

                    NeumorphTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = "Password",
                        leadingIcon = Icons.Default.Lock
                    )
                }

                // Raised Tactile Action Button
                NeumorphButton(
                    onClick = {
                        viewModel.performLogin(
                            email = email,
                            name = name,
                            idNumber = studentId
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isSignUp) "Create Account" else "Submit Access",
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue,
                        fontSize = 16.sp
                    )
                }
            }
        }

        // HIPAA Compliant Note
        Text(
            text = "Encrypted with HIPAA-compliant security layers. Please use your official @university.edu credentials.",
            style = MaterialTheme.typography.bodySmall,
            color = TextLightMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

/* =================================================================================
   3. STUDENT: SYMPTOM INTAKE CHAT SCREEN
   ================================================================================= */
@Composable
fun StudentChatScreen(
    viewModel: TriageViewModel
) {
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    var textInput by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val context = LocalContext.current

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Clinic Header & Emergency button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                NeumorphIconButton(
                    onClick = { viewModel.performLogout() },
                    icon = Icons.Default.Logout,
                    contentDescription = "Logout",
                    size = 42.dp,
                    tint = TextLightMuted
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "TriageQ",
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue,
                        fontSize = 20.sp
                    )
                    Text(
                        text = "Clinical Assistant",
                        color = TextLightMuted,
                        fontSize = 11.sp
                    )
                }
            }

            // Muted Coral Emergency Call Button
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:911"))
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AlertCoral),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Emergency,
                    contentDescription = "Emergency",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Emergency? Call EMS",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Chat Bubble list
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(messages) { msg ->
                    val isUser = msg.sender == "USER"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        if (!isUser) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .neumorphicOutset(cornerRadius = 16.dp)
                                    .align(Alignment.Bottom),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SmartToy,
                                    contentDescription = null,
                                    tint = PrimaryBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        // Bubbles
                        Box(
                            modifier = Modifier
                                .widthIn(max = 260.dp)
                                .then(
                                    if (isUser) {
                                        Modifier
                                            .neumorphicOutset(
                                                cornerRadius = 18.dp,
                                                backgroundColor = Color(0xFFD4E6F6) // slightly blue tinted
                                            )
                                    } else {
                                        Modifier.neumorphicOutset(cornerRadius = 18.dp)
                                    }
                                )
                                .padding(14.dp)
                        ) {
                            Text(
                                text = msg.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextDarkSlate
                            )
                        }

                        if (isUser) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .neumorphicOutset(cornerRadius = 16.dp)
                                    .align(Alignment.Bottom),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = PrimaryBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Thinking / typing indicators
                if (viewModel.isAILoading) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .neumorphicOutset(cornerRadius = 16.dp)
                                    .align(Alignment.Bottom),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SmartToy,
                                    contentDescription = null,
                                    tint = PrimaryBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .neumorphicOutset(cornerRadius = 18.dp)
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = "AI Clinical assistant is analyzing...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextLightMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // Intake Chat Quick Action/Chips and Input bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
            // "Finish & Categorize" button pinned above input bar
            if (messages.size >= 4) {
                NeumorphButton(
                    onClick = { viewModel.completeSymptomIntake() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    backgroundColor = Color(0xFFD5F3DB) // Soft Green highlight
                ) {
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = "Analyze",
                        tint = SecondaryGreen
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Finish Intake & Categorize",
                        fontWeight = FontWeight.Bold,
                        color = SecondaryGreen
                    )
                }
            }

            // Input Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NeumorphTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = "Describe pain, severity...",
                    modifier = Modifier.weight(1f)
                )

                NeumorphIconButton(
                    onClick = {
                        if (textInput.isNotEmpty()) {
                            viewModel.sendStudentMessage(textInput)
                            textInput = ""
                        }
                    },
                    icon = Icons.Default.Send,
                    contentDescription = "Send",
                    size = 50.dp,
                    tint = PrimaryBlue
                )
            }
        }
    }
}

/* =================================================================================
   4. STUDENT: URGENCY RESULT SCREEN
   ================================================================================= */
@Composable
fun StudentUrgencyScreen(
    viewModel: TriageViewModel
) {
    val session by viewModel.activeSession.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Back/logout navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            NeumorphIconButton(
                onClick = { viewModel.performLogout() },
                icon = Icons.Default.ExitToApp,
                contentDescription = "Home",
                size = 46.dp,
                tint = TextLightMuted
            )
        }

        // Centered Badge indicator
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val urgency = session?.urgency ?: "ROUTINE"
            val badgeColor = when (urgency) {
                "URGENT" -> AlertCoral
                "MODERATE" -> WarningAmber
                else -> SecondaryGreen
            }

            Box(
                modifier = Modifier
                    .size(160.dp)
                    .neumorphicOutset(cornerRadius = 80.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = urgency,
                        tint = badgeColor,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = urgency,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        fontSize = 18.sp
                    )
                }
            }

            // Soft-embossed Numerals
            Text(
                text = "YOUR QUEUE ID",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextLightMuted,
                letterSpacing = 1.5.sp
            )

            Box(
                modifier = Modifier
                    .neumorphicInset(cornerRadius = 16.dp)
                    .padding(horizontal = 28.dp, vertical = 12.dp)
            ) {
                Text(
                    text = session?.queueNumber ?: "TBD",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    ),
                    color = PrimaryBlue
                )
            }
        }

        // Details grid
        NeumorphCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = TextLightMuted,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Est. Wait",
                        fontSize = 11.sp,
                        color = TextLightMuted
                    )
                    Text(
                        text = "${session?.waitTimeMinutes ?: 0} Min",
                        fontWeight = FontWeight.Bold,
                        color = TextDarkSlate
                    )
                }

                Spacer(
                    modifier = Modifier
                        .height(40.dp)
                        .width(1.dp)
                        .background(TextLightMuted.copy(alpha = 0.2f))
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.MedicalInformation,
                        contentDescription = null,
                        tint = TextLightMuted,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Status",
                        fontSize = 11.sp,
                        color = TextLightMuted
                    )
                    Text(
                        text = "Registered",
                        fontWeight = FontWeight.Bold,
                        color = TextDarkSlate
                    )
                }
            }
        }

        // Proceed Button
        NeumorphButton(
            onClick = { viewModel.navigateTo(Screen.StudentLiveQueue) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "View Live Queue",
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.TrendingFlat,
                contentDescription = null,
                tint = PrimaryBlue
            )
        }
    }
}

/* =================================================================================
   5. STUDENT: LIVE QUEUE STATUS SCREEN
   ================================================================================= */
@Composable
fun StudentLiveQueueScreen(
    viewModel: TriageViewModel
) {
    val session by viewModel.activeSession.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // App Header
        Text(
            text = "Live Queue Position",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = TextDarkSlate,
            modifier = Modifier.padding(top = 8.dp)
        )

        // circular progress ring
        Box(
            modifier = Modifier
                .size(200.dp)
                .neumorphicOutset(cornerRadius = 100.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .neumorphicInset(cornerRadius = 80.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "4th",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 36.sp
                        ),
                        color = PrimaryBlue
                    )
                    Text(
                        text = "in line",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextLightMuted
                    )
                }
            }
        }

        // Live estimate wait card
        NeumorphCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .neumorphicInset(cornerRadius = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.HourglassEmpty,
                            contentDescription = null,
                            tint = PrimaryBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Estimated Waiting",
                            fontSize = 11.sp,
                            color = TextLightMuted
                        )
                        Text(
                            text = "~ ${session?.waitTimeMinutes ?: 0} Mins",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextDarkSlate
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(SecondaryGreen, shape = CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "On Track",
                        color = SecondaryGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Support Cards Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            NeumorphCard(
                modifier = Modifier.weight(1f),
                cornerRadius = 20.dp
            ) {
                Column(
                    modifier = Modifier.padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.MedicalServices,
                        contentDescription = null,
                        tint = TextLightMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Room",
                        fontSize = 11.sp,
                        color = TextLightMuted,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text(
                        text = "2A",
                        fontWeight = FontWeight.Bold,
                        color = TextDarkSlate
                    )
                }
            }

            NeumorphCard(
                modifier = Modifier.weight(1f),
                cornerRadius = 20.dp
            ) {
                Column(
                    modifier = Modifier.padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = TextLightMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Alerts",
                        fontSize = 11.sp,
                        color = TextLightMuted,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text(
                        text = "SMS & App",
                        fontWeight = FontWeight.Bold,
                        color = TextDarkSlate
                    )
                }
            }
        }

        // Cancel link (not button)
        TextButton(
            onClick = { viewModel.cancelStudentCheckIn() },
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Text(
                text = "Cancel Check-in",
                color = AlertCoral,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            )
        }
    }
}

/* =================================================================================
   6. STAFF: DASHBOARD SCREEN (including Slide-up Patient Detail)
   ================================================================================= */
@Composable
fun StaffDashboardScreen(
    viewModel: TriageViewModel
) {
    val queuedList by viewModel.queuedSessions.collectAsStateWithLifecycle()
    var staffNotesText by remember { mutableStateOf("") }

    // Synchronize detail text field notes when patient changes
    LaunchedEffect(viewModel.selectedSessionForDetail) {
        staffNotesText = viewModel.selectedSessionForDetail?.staffNotes ?: ""
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Info & Logout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .neumorphicOutset(cornerRadius = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalHospital,
                            contentDescription = null,
                            tint = SecondaryGreen
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Clinic Board",
                            fontWeight = FontWeight.Bold,
                            color = TextDarkSlate,
                            fontSize = 18.sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(SecondaryGreen, shape = CircleShape)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Staff Active",
                                color = SecondaryGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                NeumorphIconButton(
                    onClick = { viewModel.performLogout() },
                    icon = Icons.Default.ExitToApp,
                    contentDescription = "Logout",
                    size = 42.dp,
                    tint = AlertCoral
                )
            }

            // Big Tactile CALL NEXT Patient Button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ACTIVE QUEUE",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextLightMuted,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .neumorphicOutset(cornerRadius = 70.dp)
                        .pointerInput(Unit) {
                            detectTapGestures { viewModel.callNextPatient() }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.RecordVoiceOver,
                            contentDescription = "Call Next",
                            tint = PrimaryBlue,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "CALL NEXT",
                            fontWeight = FontWeight.ExtraBold,
                            color = PrimaryBlue,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // Waiting list Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Waiting Patients",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextDarkSlate
                )
                Text(
                    text = "${queuedList.size} Pending",
                    style = MaterialTheme.typography.labelMedium,
                    color = PrimaryBlue
                )
            }

            // Waiting Patients List
            if (queuedList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = "Clean queue",
                            tint = SecondaryGreen,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Queue completely clear",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextLightMuted
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(queuedList) { session ->
                        val itemColor = when (session.urgency) {
                            "URGENT" -> AlertCoral
                            "MODERATE" -> WarningAmber
                            else -> SecondaryGreen
                        }

                        // Raised student card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .neumorphicOutset(cornerRadius = 18.dp)
                                .pointerInput(Unit) {
                                    detectTapGestures {
                                        viewModel.selectedSessionForDetail = session
                                    }
                                }
                        ) {
                            // Urgency left bar
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(6.dp)
                                    .background(itemColor)
                                    .align(Alignment.CenterStart)
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = session.queueNumber,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryBlue,
                                            fontSize = 16.sp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = session.studentName,
                                            fontWeight = FontWeight.Bold,
                                            color = TextDarkSlate,
                                            fontSize = 15.sp
                                        )
                                    }
                                    Text(
                                        text = session.aiSummary.ifEmpty { "Intake in progress" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextLightMuted,
                                        modifier = Modifier.padding(top = 4.dp),
                                        maxLines = 2
                                    )
                                }

                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "${session.waitTimeMinutes}m wait",
                                        fontWeight = FontWeight.Bold,
                                        color = itemColor,
                                        fontSize = 12.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = "Details",
                                        tint = TextLightMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Staff bottom navigation pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .neumorphicOutset(cornerRadius = 24.dp)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .neumorphicInset(cornerRadius = 18.dp)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Queue Board",
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .pointerInput(Unit) {
                            detectTapGestures { viewModel.navigateTo(Screen.StaffSessionLog) }
                        }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Completed Log",
                        fontWeight = FontWeight.Bold,
                        color = TextLightMuted
                    )
                }
            }
        }

        /* =================================================================================
           7. STAFF: EXPANDED PATIENT DETAIL (Slide-up modal/overlay panel)
           ================================================================================= */
        viewModel.selectedSessionForDetail?.let { activePatient ->
            // Modal Semi-transparent Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f))
                    .pointerInput(Unit) {
                        detectTapGestures { viewModel.selectedSessionForDetail = null }
                    }
            )

            // Actual Slide-up sheet card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f)
                    .align(Alignment.BottomCenter)
                    .neumorphicOutset(cornerRadius = 32.dp)
                    .pointerInput(Unit) { /* Prevent bubble down clicks */ }
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Title Bar / Dismiss
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = activePatient.queueNumber,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PrimaryBlue,
                                    fontSize = 20.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = activePatient.studentName,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDarkSlate,
                                    fontSize = 18.sp
                                )
                            }
                            Text(
                                text = "ID: ${activePatient.studentId} • ${activePatient.studentEmail}",
                                fontSize = 11.sp,
                                color = TextLightMuted
                            )
                        }

                        NeumorphIconButton(
                            onClick = { viewModel.selectedSessionForDetail = null },
                            icon = Icons.Default.Close,
                            contentDescription = "Close",
                            size = 40.dp,
                            tint = AlertCoral
                        )
                    }

                    // Q&A Transcript area (Scrollable)
                    NeumorphCard(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        cornerRadius = 20.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(8.dp)
                        ) {
                            Text(
                                text = "INTAKE DETAILS & TRANSCRIPT",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextLightMuted,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                item {
                                    Text(
                                        text = "Symptoms Summary:",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = TextDarkSlate
                                    )
                                    Text(
                                        text = activePatient.aiSummary.ifEmpty { "AI symptom assessment pending" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextDarkSlate,
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )
                                }

                                item {
                                    Text(
                                        text = "Conversation History:",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = TextLightMuted
                                    )
                                }

                                // Quick representation of the user symptoms if no chat messages logged
                                item {
                                    Text(
                                        text = "Patient description: \"${activePatient.symptoms}\"",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextDarkSlate,
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Editable notes area (soft inset text field)
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "CLINICAL STAFF NOTES",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextLightMuted,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )

                        NeumorphTextField(
                            value = staffNotesText,
                            onValueChange = {
                                staffNotesText = it
                                viewModel.updateStaffNotes(activePatient, it)
                            },
                            placeholder = "Add vital checks, treatment plan...",
                            singleLine = false,
                            minLines = 3,
                            modifier = Modifier.height(100.dp)
                        )
                    }

                    // Action buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        NeumorphButton(
                            onClick = {
                                viewModel.markPatientComplete(activePatient, staffNotesText)
                            },
                            modifier = Modifier.weight(1f),
                            backgroundColor = Color(0xFFD5F3DB) // Soft Green background
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = SecondaryGreen
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Mark Complete",
                                color = SecondaryGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        NeumorphButton(
                            onClick = {
                                viewModel.cancelPatientVisit(activePatient)
                            },
                            modifier = Modifier.weight(1f),
                            backgroundColor = Color(0xFFF6D6D4) // Soft Coral background
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = null,
                                tint = AlertCoral
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Cancel Visit",
                                color = AlertCoral,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

/* =================================================================================
   8. STAFF: SESSION LOG SCREEN
   ================================================================================= */
@Composable
fun StaffSessionLogScreen(
    viewModel: TriageViewModel
) {
    val allLogs by viewModel.sessionLog.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Log Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Session Log",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextDarkSlate
                )
                Text(
                    text = "Completed university clinic visits",
                    color = TextLightMuted,
                    fontSize = 11.sp
                )
            }

            NeumorphIconButton(
                onClick = { viewModel.performLogout() },
                icon = Icons.Default.ExitToApp,
                contentDescription = "Logout",
                size = 42.dp,
                tint = AlertCoral
            )
        }

        // Pill filter chips (Today, This Week, All)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("Today", "This Week", "All").forEach { option ->
                NeumorphChip(
                    text = option,
                    selected = viewModel.sessionLogFilter == option,
                    onClick = { viewModel.sessionLogFilter = option },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Reverse Chronological Session Log
        if (allLogs.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.HistoryEdu,
                        contentDescription = "Empty Log",
                        tint = TextLightMuted,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No completed sessions logged",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextLightMuted
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(allLogs) { log ->
                    val borderAccentColor = when (log.status) {
                        "COMPLETED" -> SecondaryGreen
                        else -> AlertCoral
                    }

                    NeumorphCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = log.queueNumber,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryBlue,
                                        fontSize = 15.sp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = log.studentName,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDarkSlate,
                                        fontSize = 14.sp
                                    )
                                }
                                Text(
                                    text = "Completed: ${log.aiSummary.ifEmpty { log.symptoms }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextLightMuted,
                                    modifier = Modifier.padding(top = 4.dp),
                                    maxLines = 1
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .neumorphicInset(cornerRadius = 10.dp)
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = log.status,
                                    color = borderAccentColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Staff bottom navigation pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphicOutset(cornerRadius = 24.dp)
                .padding(6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .pointerInput(Unit) {
                        detectTapGestures { viewModel.navigateTo(Screen.StaffDashboard) }
                    }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Queue Board",
                    fontWeight = FontWeight.Bold,
                    color = TextLightMuted
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .neumorphicInset(cornerRadius = 18.dp)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Completed Log",
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
            }
        }
    }
}
