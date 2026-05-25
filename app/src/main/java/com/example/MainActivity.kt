package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.SocialFlowViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    SocialFlowSaaSApp(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun SocialFlowSaaSApp(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val viewModel: SocialFlowViewModel = viewModel()

    // Collect flow states
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val userState by viewModel.userState.collectAsStateWithLifecycle()
    val workspacesList by viewModel.workspaces.collectAsStateWithLifecycle()
    val accountsList by viewModel.socialAccounts.collectAsStateWithLifecycle()
    val postsList by viewModel.scheduledPosts.collectAsStateWithLifecycle()
    val logsList by viewModel.postLogs.collectAsStateWithLifecycle()
    val mediaFilesList by viewModel.mediaLibrary.collectAsStateWithLifecycle()
    val analyticsList by viewModel.analyticsData.collectAsStateWithLifecycle()
    val notificationsList by viewModel.notifications.collectAsStateWithLifecycle()
    val aiGenerationsList by viewModel.aiGenerations.collectAsStateWithLifecycle()
    val auditLogsList by viewModel.auditLogs.collectAsStateWithLifecycle()

    val liveLogsState by viewModel.liveLogs.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGenerating.collectAsStateWithLifecycle()
    val isUploadingCDN by viewModel.isUploadingCDN.collectAsStateWithLifecycle()

    var showWorkspaceMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpaceBlack)
    ) {
        // --- 1. SLATE HEADER ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepSlate)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .drawBehind {
                    drawLine(
                        color = GrayBorder,
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = 2f
                    )
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Rocket Icon with glowing background bubble
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(CyanNeon, PurpleCyber)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "SocialFlow Logo",
                        tint = SpaceBlack,
                        modifier = Modifier.size(22.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "SocialFlow",
                            color = TextLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.SansSerif
                        )
                        Text(
                            text = " AI",
                            color = CyanNeon,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                    Text(
                        text = "SaaS Platform Engine",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Workspace profile switcher chip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardSlate)
                    .clickable { showWorkspaceMenu = true }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .border(1.dp, GrayBorder, RoundedCornerShape(20.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Face,
                    contentDescription = "Workspace User",
                    tint = CyanNeon,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = userState?.name ?: "Professor Imam",
                    color = TextLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(4.dp))
                // Subscription Tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            when (userState?.subscriptionTier) {
                                "AGENCY" -> PurpleCyber
                                "PRO" -> TealNeon
                                else -> GrayBorder
                            }
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = userState?.subscriptionTier ?: "FREE",
                        color = if (userState?.subscriptionTier == "FREE") TextLight else SpaceBlack,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        // --- 2. MIDDLE CONTENT CONTAINER (RESPONSIVE SECTIONS) ---
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                },
                label = "TabTransition"
            ) { targetTab ->
                when (targetTab) {
                    "DASHBOARD" -> DashboardScreen(
                        viewModel = viewModel,
                        accounts = accountsList,
                        logs = logsList,
                        posts = postsList,
                        liveLogs = liveLogsState,
                        analytics = analyticsList,
                        notifications = notificationsList
                    )
                    "SCHEDULER" -> SchedulerScreen(
                        viewModel = viewModel,
                        posts = postsList,
                        accounts = accountsList,
                        context = context
                    )
                    "AI_CREATOR" -> AiCreatorScreen(
                        viewModel = viewModel,
                        aiGenerations = aiGenerationsList,
                        isGenerating = isGenerating,
                        context = context
                    )
                    "MEDIA_LIBRARY" -> MediaLibraryScreen(
                        viewModel = viewModel,
                        mediaFiles = mediaFilesList,
                        isUploadingCDN = isUploadingCDN,
                        context = context
                    )
                    "ADMIN_PANEL" -> AdminPanelScreen(
                        viewModel = viewModel,
                        auditLogs = auditLogsList,
                        posts = postsList,
                        flagTelemetry = viewModel.flagTelemetryEnabled.collectAsStateWithLifecycle().value,
                        flagFailures = viewModel.flagSimulatedFailures.collectAsStateWithLifecycle().value
                    )
                    "SETTINGS" -> SettingsScreen(
                        viewModel = viewModel,
                        user = userState,
                        workspaces = workspacesList
                    )
                }
            }
        }

        // Workspace selection dialog
        if (showWorkspaceMenu) {
            AlertDialog(
                onDismissRequest = { showWorkspaceMenu = false },
                title = { Text("Switch Workspace", color = TextLight, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text(
                            "Select active team channel for schedule streaming context:",
                            color = TextMuted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        workspacesList.forEach { ws ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        Toast.makeText(context, "Switched to ${ws.name}", Toast.LENGTH_SHORT).show()
                                        showWorkspaceMenu = false
                                    }
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Home, contentDescription = null, tint = CyanNeon, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(ws.name, color = TextLight, fontWeight = FontWeight.Medium)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(GrayBorder)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(ws.role, color = TextMuted, fontSize = 9.sp)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showWorkspaceMenu = false }) {
                        Text("Close", color = CyanNeon)
                    }
                },
                containerColor = DeepSlate
            )
        }

        // --- 3. PREMIUM BOTTOM NAVIGATION BAR ---
        NavigationBar(
            containerColor = DeepSlate,
            tonalElevation = 8.dp,
            modifier = Modifier.drawBehind {
                drawLine(
                    color = GrayBorder,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 2f
                )
            }
        ) {
            val navItems = listOf(
                Triple("DASHBOARD", "Home", Icons.Default.Home),
                Triple("SCHEDULER", "Planner", Icons.Default.List),
                Triple("AI_CREATOR", "AI Magic", Icons.Default.Star),
                Triple("MEDIA_LIBRARY", "CDN Vault", Icons.Default.Share),
                Triple("ADMIN_PANEL", "Operator", Icons.Default.Build),
                Triple("SETTINGS", "Settings", Icons.Default.AccountCircle)
            )

            navItems.forEach { (tabId, label, icon) ->
                val active = activeTab == tabId
                NavigationBarItem(
                    selected = active,
                    onClick = { viewModel.activeTab.value = tabId },
                    icon = {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (active) CyanNeon else TextMuted
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            color = if (active) TextLight else TextMuted,
                            fontSize = 10.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = CardSlate
                    ),
                    modifier = Modifier.testTag("nav_item_${tabId.lowercase()}")
                )
            }
        }
    }
}

// ==========================================
// SCREEN 1: DASHBOARD
// ==========================================
@Composable
fun DashboardScreen(
    viewModel: SocialFlowViewModel,
    accounts: List<SocialAccountEntity>,
    logs: List<PostLogEntity>,
    posts: List<ScheduledPostEntity>,
    liveLogs: List<String>,
    analytics: List<AnalyticsEntity>,
    notifications: List<NotificationEntity>
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Dynamic Quick Stats Row
        item {
            // Compute telemetry metrics dynamically
            val reach = analytics.sumOf { it.reachCount }
            val clicks = analytics.sumOf { it.clickCount }
            val activeQueueSize = posts.count { it.status == "QUEUED" }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Stat 1: Reach
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = DeepSlate),
                    border = BorderStroke(1.dp, GrayBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Total Reach", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = String.format("%,d", reach),
                            color = CyanNeon,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text("+12.4% wk", color = TealNeon, fontSize = 8.sp)
                    }
                }
                // Stat 2: Clicks
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = DeepSlate),
                    border = BorderStroke(1.dp, GrayBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Total Clicks", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = String.format("%,d", clicks),
                            color = TextLight,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text("CTR: %.1f%%".format(if (reach > 0) (clicks.toFloat() / reach * 100) else 0f), color = CyanNeon, fontSize = 8.sp)
                    }
                }
                // Stat 3: Queue Limit
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = DeepSlate),
                    border = BorderStroke(1.dp, GrayBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Active Queue", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$activeQueueSize posts",
                            color = PurpleCyber,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text("Celery: ACTIVE", color = TextMuted, fontSize = 8.sp)
                    }
                }
            }
        }

        // Live Celery / Redis WebSocket Log Dashboard
        item {
            Text(
                "Celery / Redis Live Thread Stream (Async Worker Websocket)",
                color = TextLight,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF030712)),
                border = BorderStroke(1.dp, GrayBorder)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    reverseLayout = false
                ) {
                    items(liveLogs) { log ->
                        Text(
                            text = log,
                            color = if (log.contains("Success", true)) TealNeon else if (log.contains("Error", true)) Color.Red else CyanNeon,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(vertical = 1.dp)
                        )
                    }
                }
            }
        }

        // Connected OAuth Platforms Status Monitor
        item {
            Text(
                "Connected SaaS Identity Integrations & Monitor",
                color = TextLight,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DeepSlate),
                border = BorderStroke(1.dp, GrayBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    accounts.forEach { acc ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (acc.platform) {
                                                "TELEGRAM" -> Color(0xFF229ED9)
                                                "TWITTER" -> Color(0xFF1DA1F2)
                                                "LINKEDIN" -> Color(0xFF0077B5)
                                                "FACEBOOK" -> Color(0xFF1877F2)
                                                else -> Color(0xFFE1306C)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = acc.platform.take(1),
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(acc.accountName, color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(acc.handle, color = TextMuted, fontSize = 9.sp)
                                }
                            }

                            // Connection health pills
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(TealNeon.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(TealNeon)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(acc.healthStatus, color = TealNeon, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Broadcaster / Notification List
        item {
            Text(
                "System Operational Notices",
                color = TextLight,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            if (notifications.isEmpty()) {
                Text("No active system alerts.", color = TextMuted, fontSize = 11.sp)
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DeepSlate),
                    border = BorderStroke(1.dp, GrayBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        notifications.take(3).forEach { notif ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = if (notif.notificationType == "BROADCAST") PurpleCyber else CyanNeon,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(notif.title, color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(notif.desc, color = TextMuted, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 2: POST SCHEDULER & CONTENT CALENDAR
// ==========================================
@Composable
fun SchedulerScreen(
    viewModel: SocialFlowViewModel,
    posts: List<ScheduledPostEntity>,
    accounts: List<SocialAccountEntity>,
    context: Context
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var hoursAhead by remember { mutableStateOf("2") }

    val selectedTargetPlatforms = remember { mutableStateListOf<String>() }
    val coroutineScope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Draft and Enqueue Premium Article",
                color = TextLight,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DeepSlate),
                border = BorderStroke(1.dp, GrayBorder)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Title Field
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Post Campaign Title") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanNeon,
                            unfocusedBorderColor = GrayBorder,
                            focusedLabelColor = CyanNeon,
                            unfocusedLabelColor = TextMuted,
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("add_item_input")
                    )

                    // Description editor field
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text("Article Payload Content (Captions & Tags)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanNeon,
                            unfocusedBorderColor = GrayBorder,
                            focusedLabelColor = CyanNeon,
                            unfocusedLabelColor = TextMuted,
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    )

                    // Target Platforms checkbox panel
                    Text("Select Target Outbound Pipelines:", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val platformIds = listOf("TELEGRAM", "TWITTER", "LINKEDIN", "FACEBOOK", "INSTAGRAM")
                        platformIds.forEach { plat ->
                            val isChecked = selectedTargetPlatforms.contains(plat)
                            FilterChip(
                                selected = isChecked,
                                onClick = {
                                    if (isChecked) selectedTargetPlatforms.remove(plat)
                                    else selectedTargetPlatforms.add(plat)
                                },
                                label = { Text(plat, fontSize = 9.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyanNeon,
                                    selectedLabelColor = SpaceBlack,
                                    containerColor = CardSlate,
                                    labelColor = TextMuted
                                )
                            )
                        }
                    }

                    // Schedule Offset configuration
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Schedule Delay offset (Hours ahead):", color = TextLight, fontSize = 12.sp)
                        OutlinedTextField(
                            value = hoursAhead,
                            onValueChange = { hoursAhead = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextLight,
                                unfocusedTextColor = TextLight,
                                focusedBorderColor = CyanNeon,
                                unfocusedBorderColor = GrayBorder
                            ),
                            modifier = Modifier.width(60.dp)
                        )
                    }

                    // Enqueue action trigger button
                    Button(
                        onClick = {
                            if (title.isEmpty() || content.isEmpty() || selectedTargetPlatforms.isEmpty()) {
                                Toast.makeText(context, "Please complete all fields and assign at least 1 target channel.", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            val timeOffset = hoursAhead.toLongOrNull() ?: 2
                            val runAt = System.currentTimeMillis() + (timeOffset * 3600000)

                            val result = viewModel.saveCustomPost(title, content, runAt, selectedTargetPlatforms.toList())
                            val success = result.first
                            val message = result.second
                            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                            if (success) {
                                // reset inputs
                                title = ""
                                content = ""
                                selectedTargetPlatforms.clear()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyanNeon),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = SpaceBlack)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add to Scheduled Redis Loop", color = SpaceBlack, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Horizontal visual divider
        item {
            Text(
                "SaaS Multi-Platform Calendar Queue Timeline",
                color = TextLight,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Show scheduled entries
        if (posts.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DeepSlate)
                ) {
                    Box(modifier = Modifier.padding(24.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("No articles found in active database loop.", color = TextMuted, fontSize = 11.sp)
                    }
                }
            }
        } else {
            items(posts) { post ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DeepSlate),
                    border = BorderStroke(1.dp, if (post.status == "QUEUED") CyanNeon else GrayBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(post.title, color = TextLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            
                            // Badge indicating state
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        when (post.status) {
                                            "PUBLISHED" -> TealNeon
                                            "QUEUED" -> CyanNeon
                                            "FAILED" -> Color.Red
                                            else -> GrayBorder
                                        }
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = post.status,
                                    color = if (post.status == "QUEUED") SpaceBlack else TextLight,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(post.content, color = TextMuted, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Spacer(modifier = Modifier.height(8.dp))

                        // Target pipelines chips
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            post.targetPlatforms.forEach { p ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(CardSlate)
                                        .border(1.dp, GrayBorder, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(p, color = CyanNeon, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            
                            Spacer(modifier = Modifier.weight(1f))

                            // Date formatting indicator
                            val df = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
                            Text(
                                text = "Run: " + df.format(Date(post.scheduleTime)),
                                color = TextMuted,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        // Options Drawer
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            if (post.status == "QUEUED") {
                                TextButton(
                                    onClick = { 
                                        coroutineScope.launch {
                                            viewModel.publishPostImmediately(post)
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp), tint = TealNeon)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Publish Now", color = TealNeon, fontSize = 11.sp)
                                }
                            }

                            IconButton(
                                onClick = { viewModel.deletePost(post) }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Draft", tint = Color.Red, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 3: AI CREATOR (GEMINI CABIN WRITER)
// ==========================================
@Composable
fun AiCreatorScreen(
    viewModel: SocialFlowViewModel,
    aiGenerations: List<AiGenerationEntity>,
    isGenerating: Boolean,
    context: Context
) {
    var searchPrompt by remember { mutableStateOf("") }
    var selectedTone by remember { mutableStateOf("Professional") }
    var includeHashtags by remember { mutableStateOf(true) }

    val tones = listOf("Professional", "Friendly", "Marketing Hype", "Deep Tech", "Corporate")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Gemini AI Copy-Engine & Caption Weaver",
                color = TextLight,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                "Access real-time generative models tuned for social metrics.",
                color = TextMuted,
                fontSize = 11.sp
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DeepSlate),
                border = BorderStroke(1.dp, GrayBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = searchPrompt,
                        onValueChange = { searchPrompt = it },
                        label = { Text("What is this post topic or theme about?") },
                        placeholder = { Text("e.g. Launching a Python fast API task scheduler") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight,
                            focusedBorderColor = CyanNeon,
                            unfocusedBorderColor = GrayBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Tone chips Row
                    Text("Select Target Audience Tone Preset:", color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(tones) { tone ->
                            FilterChip(
                                selected = selectedTone == tone,
                                onClick = { selectedTone = tone },
                                label = { Text(tone, fontSize = 9.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyanNeon,
                                    selectedLabelColor = SpaceBlack,
                                    containerColor = CardSlate,
                                    labelColor = TextMuted
                                )
                            )
                        }
                    }

                    // Add hashtags toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Add 5 dynamic relevant hashtag strings:", color = TextLight, fontSize = 12.sp)
                        Switch(
                            checked = includeHashtags,
                            onCheckedChange = { includeHashtags = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CyanNeon,
                                checkedTrackColor = CyanNeon.copy(alpha = 0.5f)
                            )
                        )
                    }

                    // Generation button
                    Button(
                        onClick = {
                            if (searchPrompt.isEmpty()) {
                                Toast.makeText(context, "Topic scope is empty. Type a topic framework first.", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            viewModel.generatePostCaption(searchPrompt, selectedTone, includeHashtags)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PurpleCyber),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isGenerating
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = TextLight)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Querying Gemini API Client...", color = TextLight)
                        } else {
                            Icon(Icons.Default.Star, contentDescription = null, tint = TextLight)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Generate Optimized Air Copy", color = TextLight, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Scroll generation audit list
        item {
            Text(
                "Generated Outputs in Local Buffer",
                color = TextLight,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (aiGenerations.isEmpty()) {
            item {
                Text("No previous generations recorded.", color = TextMuted, fontSize = 11.sp)
            }
        } else {
            items(aiGenerations) { gen ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DeepSlate),
                    border = BorderStroke(1.dp, GrayBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Topic: " + gen.prompt.take(30) + "...", color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(PurpleCyber.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(gen.systemPreset, color = PurpleCyber, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(gen.generatedCaption, color = TextLight, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(gen.hashtags, color = CyanNeon, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        
                        // Action Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Copy to clipboard
                            IconButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val cd = ClipData.newPlainText("SocialFlow AI Caption", "${gen.generatedCaption}\n\n${gen.hashtags}")
                                    cm.setPrimaryClip(cd)
                                    Toast.makeText(context, "Copied caption package to clipboard!", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Copy Content", tint = TextMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 4: MEDIA LIBRARY & TELEGRAM CDN
// ==========================================
@Composable
fun MediaLibraryScreen(
    viewModel: SocialFlowViewModel,
    mediaFiles: List<MediaFileEntity>,
    isUploadingCDN: Boolean,
    context: Context
) {
    var cdnFilename by remember { mutableStateOf("") }
    var mockFileSizeMb by remember { mutableStateOf("4") }
    val coroutineScope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Secure Private Telegram CDN & Media Vault",
                color = TextLight,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                "Upload assets using private Telegram shards, generating metadata maps & encrypted streams.",
                color = TextMuted,
                fontSize = 11.sp
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DeepSlate),
                border = BorderStroke(1.dp, GrayBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Upload Media File to Telegram Storage Shard", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = cdnFilename,
                        onValueChange = { cdnFilename = it },
                        label = { Text("Local File Name to Vault") },
                        placeholder = { Text("e.g. system_chart.png") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight,
                            focusedBorderColor = CyanNeon,
                            unfocusedBorderColor = GrayBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Mock payload size (Megabytes):", color = TextLight, fontSize = 12.sp)
                        OutlinedTextField(
                            value = mockFileSizeMb,
                            onValueChange = { mockFileSizeMb = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextLight,
                                unfocusedTextColor = TextLight,
                                focusedBorderColor = CyanNeon,
                                unfocusedBorderColor = GrayBorder
                            ),
                            modifier = Modifier.width(60.dp)
                        )
                    }

                    Button(
                        onClick = {
                            if (cdnFilename.isEmpty()) {
                                Toast.makeText(context, "Filename is missing.", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            val sizeMB = mockFileSizeMb.toLongOrNull() ?: 4
                            val bSize = sizeMB * 1024 * 1024

                            coroutineScope.launch {
                                val success = viewModel.uploadFileToTelegramCDN(cdnFilename, bSize, "image/jpeg")
                                if (success) {
                                    Toast.makeText(context, "Asset mirrored to Telegram CDN!", Toast.LENGTH_SHORT).show()
                                    cdnFilename = ""
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TealNeon),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isUploadingCDN
                    ) {
                        if (isUploadingCDN) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = SpaceBlack)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Mirroring to Channel Shards...", color = SpaceBlack)
                        } else {
                            Icon(Icons.Default.Add, contentDescription = null, tint = SpaceBlack)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Secure Mirror to Telegram CDN", color = SpaceBlack, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text(
                "Indexed Media Vault Assets",
                color = TextLight,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (mediaFiles.isEmpty()) {
            item {
                Text("No assets located in Telegram Cloud space.", color = TextMuted, fontSize = 11.sp)
            }
        } else {
            items(mediaFiles) { mf ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DeepSlate),
                    border = BorderStroke(1.dp, GrayBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = TealNeon, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(mf.filename, color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("Size: %.1f MB".format(mf.fileSize.toFloat() / (1024 * 1024)), color = TextMuted, fontSize = 9.sp)
                                }
                            }

                            // Deduplication status bubble
                            if (mf.isDeduplicated) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(CyanNeon.copy(alpha = 0.2f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("DEDUPLICATED", color = CyanNeon, fontSize = 7.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        
                        // Storage detailed metrics
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0F172A))
                                .padding(8.dp)
                                .clip(RoundedCornerShape(6.dp))
                        ) {
                            Text("Target Telegram Shard: " + mf.telegramChannelId, color = TextMuted, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                            Text("Telegram File Key: " + mf.telegramFileId.take(16) + "...", color = TextMuted, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                            Text("Host Msg UID: " + mf.telegramMessageId, color = TextMuted, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Temporary Stream Link copied
                        Button(
                            onClick = {
                                val link = viewModel.generateTemporaryStreamLink(mf)
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val cd = ClipData.newPlainText("Streaming Lease Link", link)
                                cm.setPrimaryClip(cd)
                                Toast.makeText(context, "Encrypted temporary CDN streaming link copied!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CardSlate),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = CyanNeon, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Acquire Temporary CDN Stream Link", color = TextLight, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 5: ADMIN PANEL CONTROLS & MONITOR
// ==========================================
@Composable
fun AdminPanelScreen(
    viewModel: SocialFlowViewModel,
    auditLogs: List<AuditLogEntity>,
    posts: List<ScheduledPostEntity>,
    flagTelemetry: Boolean,
    flagFailures: Boolean
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Platform Operations & Admin Center",
                color = TextLight,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                "Superuser diagnostic controls for queues, brokers, telemetry metrics and system logs.",
                color = TextMuted,
                fontSize = 11.sp
            )
        }

        // Toggles & System Flags
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DeepSlate),
                border = BorderStroke(1.dp, GrayBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("System Toggles & Feature Flags", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Continuous Performance Telemetry", color = TextLight, fontSize = 11.sp)
                            Text("Streams analytics queue logs directly to clients", color = TextMuted, fontSize = 9.sp)
                        }
                        Switch(
                            checked = flagTelemetry,
                            onCheckedChange = { viewModel.flagTelemetryEnabled.value = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = CyanNeon)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Simulate OAuth Handshake Failures", color = TextLight, fontSize = 11.sp)
                            Text("Force 403 authorization lock timeouts for dry testing", color = TextMuted, fontSize = 9.sp)
                        }
                        Switch(
                            checked = flagFailures,
                            onCheckedChange = { viewModel.flagSimulatedFailures.value = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.Red)
                        )
                    }
                }
            }
        }

        // Operator Fast Commands
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DeepSlate),
                border = BorderStroke(1.dp, GrayBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Trigger Global Action Hooks", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                    Button(
                        onClick = { viewModel.clearDatabaseQueues() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF991B1B)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Force Clear Scheduled Redis Posting Queues", color = TextLight, fontSize = 11.sp)
                    }

                    Button(
                        onClick = { viewModel.broadcastSystemNotification("System Maintenance Scheduled", "SocialFlow cloud clusters will undergo rolling updates at 04:00 UTC.") },
                        colors = ButtonDefaults.buttonColors(containerColor = PurpleCyber),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Broadcast System-Wide Alert Notification", color = TextLight, fontSize = 11.sp)
                    }
                }
            }
        }

        // Audit Logs Explorer
        item {
            Text(
                "SaaS Audit Logs (Security Trace)",
                color = TextLight,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (auditLogs.isEmpty()) {
            item { Text("Audit trail archive empty.", color = TextMuted, fontSize = 11.sp) }
        } else {
            items(auditLogs) { audit ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(audit.actionName, color = CyanNeon, fontSize = 11.sp, fontWeight = FontWeight.Black)
                            val df = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())
                            Text(df.format(Date(audit.timestamp)), color = TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Actor: " + audit.actor, color = TextLight, fontSize = 10.sp)
                        Text("Details: " + audit.details, color = TextMuted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 6: ACCOUNT SETTINGS & SIGN OUT
// ==========================================
@Composable
fun SettingsScreen(
    viewModel: SocialFlowViewModel,
    user: UserEntity?,
    workspaces: List<WorkspaceEntity>
) {
    var editName by remember { mutableStateOf("") }
    var userApiKeyInput by remember { mutableStateOf("") }

    var linkAccountPlatform by remember { mutableStateOf("TELEGRAM") }
    var linkAccountHandle by remember { mutableStateOf("@") }

    val platformOptions = listOf("TELEGRAM", "TWITTER", "LINKEDIN", "FACEBOOK", "INSTAGRAM")

    LaunchedEffect(user) {
        if (user != null) {
            editName = user.name
            userApiKeyInput = user.geminiApiKey
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Account Config & Workspace Setup",
                color = TextLight,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black
            )
        }

        // Active workspace billing configurations
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DeepSlate),
                border = BorderStroke(1.dp, GrayBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Select SaaS Subscription Tier Plan", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val plans = listOf("FREE", "PRO", "AGENCY")
                        plans.forEach { p ->
                            val isSelected = user?.subscriptionTier == p
                            Button(
                                onClick = { viewModel.updateSubscriptionTier(p) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) CyanNeon else CardSlate
                                ),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    p,
                                    color = if (isSelected) SpaceBlack else TextLight,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Text(
                        text = when(user?.subscriptionTier) {
                            "FREE" -> "Limits active queued scheduled drafts to maximum 3 posts."
                            "PRO" -> "Unlocks unlimited drafts and standard AI generators."
                            else -> "Unlocks team visual dashboard, custom private telegram storage sharding & broad-alerts."
                        },
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Auth management (Gemini API security configuration)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DeepSlate),
                border = BorderStroke(1.dp, GrayBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Personal Settings Credentials Overwrite", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                    Text(
                        "Configure a custom Gemini API Key below if you prefer to bypass standard server quotas:",
                        color = TextMuted,
                        fontSize = 11.sp
                    )

                    OutlinedTextField(
                        value = userApiKeyInput,
                        onValueChange = { userApiKeyInput = it },
                        label = { Text("Gemini API Client Secret Token") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight,
                            focusedBorderColor = CyanNeon,
                            unfocusedBorderColor = GrayBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = { viewModel.saveGeminiApiKey(userApiKeyInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = CyanNeon),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Overwrite Secure Key", color = SpaceBlack, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // OAuth quick emulator connector
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DeepSlate),
                border = BorderStroke(1.dp, GrayBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("OAuth Emulator Profile Integrator", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(platformOptions) { plat ->
                            FilterChip(
                                selected = linkAccountPlatform == plat,
                                onClick = { linkAccountPlatform = plat },
                                label = { Text(plat, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyanNeon,
                                    selectedLabelColor = SpaceBlack,
                                    containerColor = CardSlate,
                                    labelColor = TextMuted
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = linkAccountHandle,
                        onValueChange = { linkAccountHandle = it },
                        label = { Text("Account Handle, User ID, or Bot API token") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight,
                            focusedBorderColor = CyanNeon,
                            unfocusedBorderColor = GrayBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            if (linkAccountHandle.isEmpty()) return@Button
                            viewModel.linkNewAccount(linkAccountPlatform, linkAccountHandle)
                            // reset handle
                            linkAccountHandle = "@"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TealNeon),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Connect Platform", color = SpaceBlack, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
