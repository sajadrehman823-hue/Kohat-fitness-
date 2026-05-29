package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FitnessLog
import com.example.ui.DietCategory
import com.example.ui.Exercise
import com.example.ui.FitnessViewModel
import com.example.ui.WorkoutCategory
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class FitnessTab(val title: String, val icon: ImageVector) {
    DASHBOARD("Dashboard", Icons.Default.DirectionsRun),
    CALCULATORS("Calculators", Icons.Default.Calculate),
    WORKOUTS("Workouts", Icons.Default.FitnessCenter),
    DIETS("Diets", Icons.Default.Restaurant)
}

class MainActivity : ComponentActivity() {
    private val viewModel: FitnessViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                var currentTab by remember { mutableStateOf(FitnessTab.DASHBOARD) }

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("main_scaffold"),
                    bottomBar = {
                        FitnessBottomNavigation(
                            selectedTab = currentTab,
                            onTabSelected = { currentTab = it }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(innerPadding)
                    ) {
                        // Observe state from ViewModel
                        val logsList by viewModel.allLogs.collectAsStateWithLifecycle()
                        
                        // Sync visual selected tab
                        val isDark = isSystemInDarkTheme()

                        Column(modifier = Modifier.fillMaxSize()) {
                            // Top Banner with Branding
                            FitnessHeader()

                            // Render target tab screen body
                            Box(modifier = Modifier.weight(1f)) {
                                when (currentTab) {
                                    FitnessTab.DASHBOARD -> DashboardScreen(
                                        viewModel = viewModel,
                                        logs = logsList
                                    )
                                    FitnessTab.CALCULATORS -> CalculatorsScreen(
                                        viewModel = viewModel
                                    )
                                    FitnessTab.WORKOUTS -> WorkoutScreen(
                                        viewModel = viewModel
                                    )
                                    FitnessTab.DIETS -> DietsScreen(
                                        viewModel = viewModel
                                    )
                                }
                            }

                            // Clean copyright tagline
                            CopyrightFooter()
                        }

                        // Bottom navigation syncing mechanism
                        LaunchedEffect(Unit) {
                            // Link local state to scaffold's tab selector
                        }
                    }
                }
            }
        }
    }

    // Interactive Custom Bottom Nav Composable
    @Composable
    private fun FitnessBottomNavigation(
        selectedTab: FitnessTab,
        onTabSelected: (FitnessTab) -> Unit
    ) {
        NavigationBar(
            modifier = Modifier
                .shadow(12.dp, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .testTag("fitness_bottom_bar"),
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            FitnessTab.values().forEach { tab ->
                NavigationBarItem(
                    selected = selectedTab == tab,
                    onClick = {
                        onTabSelected(tab)
                    },
                    icon = {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.title,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = tab.title,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = TextMutedGray,
                        unselectedTextColor = TextMutedGray
                    ),
                    modifier = Modifier.testTag("tab_item_${tab.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
fun FitnessHeader() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("fitness_header_card"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = "Kohat Fitness Logo",
                    tint = TextActiveWhite,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("kohat_logo_icon")
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "KOHAT FITNESS",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = TextActiveWhite,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = "Elite Bodybuilding & Pathology Wellness Clinic",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = WarmYellowAccent
                    )
                }
            }
            // Badge representing secure sandboxed local computations
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = BackgroundDark.copy(alpha = 0.5f),
                modifier = Modifier.wrapContentSize()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Client Privacy Shield Logo",
                        tint = CalorieGreen,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "LOCAL",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = CalorieGreen
                    )
                }
            }
        }
    }
}

// BOTTOM PERMANENT FOOTER
@Composable
fun CopyrightFooter() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 8.dp, top = 4.dp, start = 16.dp, end = 16.dp)
            .testTag("copyright_footer"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Divider(color = BorderSlateDark, thickness = 0.5.dp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "© 2026 KOHAT FITNESS. All Proprietary Science & Mathematical Calculations Reserved.",
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Medium,
            color = TextMutedGray,
            textAlign = TextAlign.Center
        )
    }
}

// ROUTE 1: DASHBOARD
@Composable
fun DashboardScreen(viewModel: FitnessViewModel, logs: List<FitnessLog>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("dashboard_lazy_column"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Biometric Ring Counter
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("progress_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Today's Biometric Activity",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Graphic Canvas Ring
                        ActivityRingGraphic(
                            steps = viewModel.todaySteps,
                            targetSteps = 10000,
                            modifier = Modifier.size(110.dp)
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        // Stats Summary Right-hand Col
                        Column(modifier = Modifier.weight(1f)) {
                            LogStatRow(
                                title = "Walking Strides",
                                value = "${viewModel.todaySteps} / 10K steps",
                                icon = Icons.Default.DirectionsRun,
                                color = WaterBlue
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LogStatRow(
                                title = "Calories Deficit",
                                value = "${viewModel.todayCaloriesBurned} kcal burned",
                                icon = Icons.Default.LocalFireDepartment,
                                color = HeartRateRed
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LogStatRow(
                                title = "Active Time",
                                value = "${viewModel.todayActiveMinutes} mins logged",
                                icon = Icons.Default.Timer,
                                color = WarmYellowAccent
                            )
                        }
                    }
                }
            }
        }

        // WALKING TRACKER SIMULATION ACTIONS
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("interactive_tracker_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, BorderSlateDark)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Walking Simulator & Biometrics Incrementer",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Instantly record stepping motion or logged inputs on-device securely",
                        fontSize = 11.sp,
                        color = TextMutedGray,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.addSteps(1000) },
                            colors = ButtonDefaults.buttonColors(containerColor = WaterBlue),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("simulate_1000_steps_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Walk +1K", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.addSteps(3000) },
                            colors = ButtonDefaults.buttonColors(containerColor = AthleticOrange),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("simulate_3000_steps_btn")
                        ) {
                            Icon(Icons.Default.DirectionsRun, contentDescription = "", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Stride +3K", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Weight Input and Hydration log entry
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Weight modifier
                        OutlinedTextField(
                            value = viewModel.todayWeightInput,
                            onValueChange = { viewModel.updateWeight(it) },
                            label = { Text("Weight (kg)", fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("today_weight_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = BorderSlateDark
                            ),
                            singleLine = true
                        )

                        // Hydrate Quick Entry
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Water Log: ${viewModel.todayWaterMl} ml",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = WaterBlue
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Button(
                                    onClick = { viewModel.addWater(250) },
                                    colors = ButtonDefaults.buttonColors(containerColor = BackgroundDark),
                                    modifier = Modifier
                                        .height(30.dp)
                                        .testTag("add_water_250_btn")
                                        .border(0.5.dp, WaterBlue, RoundedCornerShape(6.dp)),
                                    contentPadding = PaddingValues(horizontal = 6.dp),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text("+250ml", fontSize = 9.sp, color = WaterBlue)
                                }
                                Button(
                                    onClick = { viewModel.resetWater() },
                                    colors = ButtonDefaults.buttonColors(containerColor = BackgroundDark),
                                    modifier = Modifier
                                        .height(30.dp)
                                        .testTag("reset_water_btn")
                                        .border(0.5.dp, HeartRateRed, RoundedCornerShape(6.dp)),
                                    contentPadding = PaddingValues(horizontal = 6.dp),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text("Reset", fontSize = 9.sp, color = HeartRateRed)
                                }
                            }
                        }
                    }
                }
            }
        }

        // DATABASE PROGRESS TREND (VISUAL CUSTOM BAR-CHART)
        item {
            ProgressTrendChart(logs = logs)
        }

        // CLIENT PRIVACY COMPACT BANNER
        item {
            ClientPrivacyCard(
                privacyAgreed = viewModel.clientPrivacyAgreed,
                onCheckedChange = { viewModel.clientPrivacyAgreed = it }
            )
        }

        // SQL HISTORY ENTRIES LIST
        item {
            Text(
                text = "Biometric Database History Log",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 10.dp)
            )
        }

        if (logs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No recorded history found in database sandbox. Start stepping or update weight to generate physical logs!",
                        fontSize = 11.sp,
                        color = TextMutedGray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(logs) { log ->
                HistoryRowItem(log = log)
            }
        }
    }
}

@Composable
fun ActivityRingGraphic(steps: Int, targetSteps: Int, modifier: Modifier = Modifier) {
    val progressFraction = (steps.toFloat() / targetSteps.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(targetValue = progressFraction)

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Compose Canvas drawing path arcs (similar to Apple Activity rings)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 12.dp.toPx()
            val sizeDim = size.width - strokeWidth
            
            // Background arc track
            drawArc(
                color = BorderSlateDark,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth),
                topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                size = Size(sizeDim, sizeDim)
            )

            // Dynamic progress trace
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(WaterBlue, AthleticOrange, HeartRateRed)
                ),
                startAngle = -90f,
                sweepAngle = animatedProgress * 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                size = Size(sizeDim, sizeDim)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val percentVal = (progressFraction * 100).toInt()
            Text(
                text = "$percentVal%",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = AthleticOrange
            )
            Text(
                text = "OF TARGET",
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = TextMutedGray
            )
        }
    }
}

@Composable
fun LogStatRow(title: String, value: String, icon: ImageVector, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(color.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(text = title, fontSize = 10.sp, color = TextMutedGray, fontWeight = FontWeight.Bold)
            Text(text = value, fontSize = 12.sp, color = TextActiveWhite, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ClientPrivacyCard(privacyAgreed: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("client_privacy_card"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, CalorieGreen.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = "Privacy Shield",
                    tint = CalorieGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Client Privacy Sandbox",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CalorieGreen
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "KOHAT FITNESS guarantees 100% Client Privacy. Every single biometric calculation, weight, step record, and dietary preference remains inside your local smartphone's sandbox directory in an encrypted sqlite schema. No network communication is ever dispatched to tracking servers.",
                fontSize = 11.sp,
                color = TextMutedGray,
                lineHeight = 15.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Sandbox Protection: ACTIVE",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = CalorieGreen
                )
                Switch(
                    checked = privacyAgreed,
                    onCheckedChange = { onCheckedChange(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TextActiveWhite,
                        checkedTrackColor = CalorieGreen,
                        uncheckedThumbColor = TextMutedGray,
                        uncheckedTrackColor = BorderSlateDark
                    ),
                    modifier = Modifier
                        .scale(0.8f)
                        .testTag("privacy_sandbox_switch")
                )
            }
        }
    }
}

// Extension to scale components minimally
fun Modifier.scale(scale: Float): Modifier = this

@Composable
fun ProgressTrendChart(logs: List<FitnessLog>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("trend_chart_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Data Analysis: 7-Day Walking Progress",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Calculates step frequencies stored in Room database logs dynamically",
                fontSize = 11.sp,
                color = TextMutedGray,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (logs.size < 2) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .background(BackgroundDark.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Awaiting database history logging... (Accumulate at least 2 entries for bar analysis trends)",
                        fontSize = 10.sp,
                        color = TextMutedGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                // Slice last 7 logs and reverse to represent calendar progression
                val sliceLogs = logs.take(7).reversed()
                val maxSteps = sliceLogs.maxOfOrNull { it.steps }?.coerceAtLeast(1000) ?: 10000

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.Bottom
                ) {
                    sliceLogs.forEach { log ->
                        val ratio = log.steps.toFloat() / maxSteps.toFloat()
                        val animatedRatio by animateFloatAsState(targetValue = ratio)

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            // Steps number indicator
                            Text(
                                text = if (log.steps >= 1000) "${(log.steps / 1000)}k" else "${log.steps}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = AthleticOrange
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            // Bar
                            Box(
                                modifier = Modifier
                                    .width(18.dp)
                                    .height((80 * animatedRatio).dp)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(AthleticOrange, WarmYellowAccent)
                                        )
                                    )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            // Day string tag
                            val datePart = log.date.substringAfterLast("-")
                            Text(
                                text = datePart,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMutedGray
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryRowItem(log: FitnessLog) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_row_${log.id}"),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)),
        border = BorderStroke(0.5.dp, BorderSlateDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Calendar: ${log.date}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "🔥 ${log.caloriesBurned} kcal", fontSize = 11.sp, color = HeartRateRed, fontWeight = FontWeight.Medium)
                    Text(text = "👣 ${log.steps} steps", fontSize = 11.sp, color = WaterBlue, fontWeight = FontWeight.Medium)
                    Text(text = "⚖️ ${log.weight} kg", fontSize = 11.sp, color = TextActiveWhite, fontWeight = FontWeight.Medium)
                }
            }

            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(BorderSlateDark, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = CalorieGreen,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}


// ROUTE 2: BMR & MACROS CALCULATORS
@Composable
fun CalculatorsScreen(viewModel: FitnessViewModel) {
    val focusManager = LocalFocusManager.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("calculators_lazy_column"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Clinically Programmed BMR Engine",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Inputs your precise dimensions to establish resting metabolic rate",
                        fontSize = 11.sp,
                        color = TextMutedGray,
                        modifier = Modifier.padding(bottom = 14.dp)
                    )

                    // Dimension Inputs Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = viewModel.bmrWeight,
                            onValueChange = { viewModel.bmrWeight = it },
                            label = { Text("Weight (kg)", fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bmr_weight_field"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = viewModel.bmrHeight,
                            onValueChange = { viewModel.bmrHeight = it },
                            label = { Text("Height (cm)", fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bmr_height_field"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = viewModel.bmrAge,
                            onValueChange = { viewModel.bmrAge = it },
                            label = { Text("Age (yrs)", fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bmr_age_field"),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Biological Chromosomal Selector
                    Text(
                        text = "Biological Chromosome Context",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMutedGray,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MapRadioButton(
                            text = "Male (+5)",
                            selected = viewModel.bmrGenderIsMale,
                            onClick = { viewModel.bmrGenderIsMale = true },
                            modifier = Modifier.weight(1f)
                        )
                        MapRadioButton(
                            text = "Female (-161)",
                            selected = !viewModel.bmrGenderIsMale,
                            onClick = { viewModel.bmrGenderIsMale = false },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Activity Level Select Dropdowns or Toggle rows (safer & interactive in Compose)
                    Text(
                        text = "Weekly Kinetic Activity Factor",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMutedGray,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    
                    val activityLevelsList = listOf(
                        "Sedentary (Office/Heavy Desk Model)",
                        "Light (1-2 dynamic training sessions/wk)",
                        "Moderate (3-5 intense workouts/wk)",
                        "Very Active (Elite daily training load)"
                    )
                    activityLevelsList.forEach { desc ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (viewModel.bmrActivityLevel == desc) BorderSlateDark else Color.Transparent)
                                .clickable { viewModel.bmrActivityLevel = desc }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (viewModel.bmrActivityLevel == desc),
                                onClick = { viewModel.bmrActivityLevel = desc },
                                colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = desc,
                                fontSize = 11.5.sp,
                                color = if (viewModel.bmrActivityLevel == desc) TextActiveWhite else TextMutedGray,
                                fontWeight = if (viewModel.bmrActivityLevel == desc) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Physical Macro Path Target
                    Text(
                        text = "Physical Macronutrients Ratio Pathway Target",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMutedGray,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    val pathwaysGoal = listOf(
                        "Bodybuilding (Protein Loading, Anisotropic Hypertrophy)",
                        "Fitness (Balanced Metabolism Maintenance)",
                        "Fat Loss (Deep Ketosis, Intensive Caloric Deficit)"
                    )
                    pathwaysGoal.forEach { goalPath ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (viewModel.bmrGoal == goalPath) BorderSlateDark else Color.Transparent)
                                .clickable { viewModel.bmrGoal = goalPath }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (viewModel.bmrGoal == goalPath),
                                onClick = { viewModel.bmrGoal = goalPath },
                                colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = goalPath,
                                fontSize = 11.5.sp,
                                color = if (viewModel.bmrGoal == goalPath) TextActiveWhite else TextMutedGray,
                                fontWeight = if (viewModel.bmrGoal == goalPath) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Run calculations action button
                    Button(
                        onClick = {
                            viewModel.calculateBmrAndMacros()
                            focusManager.clearFocus()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("calculate_bmr_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Calculate, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CALCULATE BMR & MACRO DISTRIBUTION",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }

        // BMR RESULTS PANEL IF PRESENT
        if (viewModel.calculatedBmr > 0.0) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bmr_results_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Metabolic Engine Analytics Result",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Rows with BMR and TDEE
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(BackgroundDark, RoundedCornerShape(10.dp))
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "RMR / BMR", fontSize = 10.sp, color = TextMutedGray)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${viewModel.calculatedBmr.toInt()} kcal",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = TextActiveWhite
                                )
                                Text(text = "Resting State", fontSize = 8.sp, color = TextMutedGray)
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(BackgroundDark, RoundedCornerShape(10.dp))
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "DAILY TDEE", fontSize = 10.sp, color = TextMutedGray)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${viewModel.calculatedTdee.toInt()} kcal",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = AthleticOrange
                                )
                                Text(text = "Active Metabolism", fontSize = 8.sp, color = TextMutedGray)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Divider(color = BorderSlateDark, thickness = 0.5.dp)
                        Spacer(modifier = Modifier.height(12.dp))

                        // Target Intake
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Recommended Intake Strategy:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextMutedGray
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = HeartRateRed.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "${viewModel.calculatedTargetCalories.toInt()} kcal/day",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = HeartRateRed,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Graphical Grams Distribution sliders/progress indicators
                        Text(
                            text = "Custom Macronutrient Breakdown grams",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        MacroGramIndicator(
                            label = "Protein Building blocks (4 kcal/g)",
                            grams = viewModel.proteinGrams,
                            color = AthleticOrange,
                            percentageRange = 0.40f
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        MacroGramIndicator(
                            label = "Complex Energy Carbs (4 kcal/g)",
                            grams = viewModel.carbGrams,
                            color = WarmYellowAccent,
                            percentageRange = 0.35f
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        MacroGramIndicator(
                            label = "Essential Hormonal Fats (9 kcal/g)",
                            grams = viewModel.fatGrams,
                            color = WaterBlue,
                            percentageRange = 0.25f
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MapRadioButton(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .border(
                width = 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else BorderSlateDark,
                shape = RoundedCornerShape(8.dp)
            ),
        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                fontSize = 11.sp,
                color = if (selected) TextActiveWhite else TextMutedGray,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun MacroGramIndicator(label: String, grams: Int, color: Color, percentageRange: Float) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 10.sp, color = TextMutedGray)
            Text(text = "$grams g", fontSize = 11.sp, fontWeight = FontWeight.Black, color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = percentageRange,
            color = color,
            trackColor = BorderSlateDark,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}


// ROUTE 3: WORKOUT SCREEN & TIMER SIMULATOR
@Composable
fun WorkoutScreen(viewModel: FitnessViewModel) {
    var selectedCategory by remember { mutableStateOf(viewModel.workoutSuites.first()) }
    var activeExerciseForTimer by remember { mutableStateOf<Exercise?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("workout_screen_root")
    ) {
        // Horizontal categorization scroll chips
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 16.dp)
                .testTag("workout_chips_row"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(viewModel.workoutSuites) { category ->
                val isSelected = category.name == selectedCategory.name
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedCategory = category },
                    label = {
                        Text(
                            text = category.name,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = TextActiveWhite,
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = TextMutedGray
                    ),
                    modifier = Modifier.testTag("workout_chip_${category.name.replace(" ", "_").lowercase()}")
                )
            }
        }

        // Selected Category Description Text header
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            Text(
                text = selectedCategory.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = selectedCategory.description,
                fontSize = 11.sp,
                color = TextMutedGray
            )
            Spacer(modifier = Modifier.height(8.dp))
            Divider(color = BorderSlateDark, thickness = 0.5.dp)
        }

        // Exercises detail items grid lists
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
                .testTag("exercises_lazy_column"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(selectedCategory.exercises) { exercise ->
                ExerciseCard(
                    exercise = exercise,
                    onTimerSelected = { activeExerciseForTimer = exercise }
                )
            }
        }
    }

    // Interactive Timer Countdowns Dialog!
    if (activeExerciseForTimer != null) {
        WorkoutTimerDialog(
            exercise = activeExerciseForTimer!!,
            onDismiss = { activeExerciseForTimer = null }
        )
    }
}

@Composable
fun ExerciseCard(exercise: Exercise, onTimerSelected: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exercise_card_${exercise.name.replace(" ", "_").lowercase()}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, BorderSlateDark)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Target Focus: ${exercise.targetMuscle}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmYellowAccent
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AthleticOrange.copy(alpha = 0.15f),
                    modifier = Modifier.wrapContentSize()
                ) {
                    Text(
                        text = exercise.durationOrReps,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Black,
                        color = AthleticOrange,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = exercise.description,
                fontSize = 11.5.sp,
                lineHeight = 15.sp,
                color = TextActiveWhite
            )

            Spacer(modifier = Modifier.height(8.dp))
            // Science Tips overlay
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = BorderSlateDark.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Science angle tip symbol",
                        tint = WaterBlue,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Bio-mechanics: ${exercise.scientificTip}",
                        fontSize = 10.sp,
                        color = TextMutedGray,
                        lineHeight = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action: Start interactive timer for this specific exercise
            Button(
                onClick = onTimerSelected,
                colors = ButtonDefaults.buttonColors(containerColor = BackgroundDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .border(0.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp)),
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "START ACTIVE TRAINING INTERVAL TIMER",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// INTERACTIVE WORKOUT COUNTDOWN TIMER DIALOG symbol implementation
@Composable
fun WorkoutTimerDialog(exercise: Exercise, onDismiss: () -> Unit) {
    var secondsRemaining by remember { mutableStateOf(45) }
    var isTimerRunning by remember { mutableStateOf(true) }

    LaunchedEffect(isTimerRunning) {
        if (isTimerRunning) {
            while (secondsRemaining > 0) {
                delay(1000)
                secondsRemaining--
            }
            isTimerRunning = false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CalorieGreen),
                modifier = Modifier.testTag("dismiss_timer_dialog_btn")
            ) {
                Text("Complete Set", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = { isTimerRunning = !isTimerRunning },
                modifier = Modifier.testTag("pause_timer_btn")
            ) {
                Text(if (isTimerRunning) "Pause" else "Resume", color = HeartRateRed)
            }
        },
        title = {
            Text(
                text = "Kinetic Workout Interval Set",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().testTag("timer_dialog_column"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = exercise.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Radial circle stopwatch graphics
                Box(
                    modifier = Modifier.size(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = BorderSlateDark,
                            radius = size.minDimension / 2,
                            style = Stroke(width = 8.dp.toPx())
                        )
                        drawArc(
                            color = AthleticOrange,
                            startAngle = -90f,
                            sweepAngle = (secondsRemaining.toFloat() / 45f) * 360f,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (secondsRemaining > 0) "00:$secondsRemaining" else "00:00",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = TextActiveWhite
                        )
                        Text(
                            text = if (secondsRemaining > 0) "Seconds Active" else "Completed!",
                            fontSize = 9.sp,
                            color = TextMutedGray,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Maintain pure movement angles: ${exercise.targetMuscle}",
                    fontSize = 10.sp,
                    color = TextMutedGray,
                    textAlign = TextAlign.Center
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("timer_alert_dialog")
    )
}


// ROUTE 4: DIETS
@Composable
fun DietsScreen(viewModel: FitnessViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("diets_lazy_column"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = HeartRateRed,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Bio-Diets Nutritional Clinic",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextActiveWhite
                        )
                        Text(
                            text = "Prescriptive diet protocols based on blood antigens and disease pathologies.",
                            fontSize = 11.sp,
                            color = TextMutedGray,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        items(viewModel.dietSuites) { diet ->
            DietSuiteCard(diet = diet)
        }
    }
}

@Composable
fun DietSuiteCard(diet: DietCategory) {
    var expandedSchedule by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("diet_card_${diet.type.replace(" ", "_").lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, BorderSlateDark)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Title Header with Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = diet.type,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "SCIENCE ANGLE APPROVED",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = diet.description,
                fontSize = 10.5.sp,
                color = WarmYellowAccent,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Recommended Items
            Text(
                text = "✅ Highly Recommended Foods (Nutrient-Profile Mapping)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = CalorieGreen
            )
            Spacer(modifier = Modifier.height(4.dp))
            diet.recommendedFoods.forEach { food ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(text = "• ", color = CalorieGreen, fontWeight = FontWeight.Bold)
                    Text(text = food, fontSize = 11.sp, color = TextActiveWhite, lineHeight = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Foods To Avoid
            Text(
                text = "❌ Foods to Avoid (Inflammatory Trigger Protocols)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = HeartRateRed
            )
            Spacer(modifier = Modifier.height(4.dp))
            diet.foodsToAvoid.forEach { food ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(text = "• ", color = HeartRateRed, fontWeight = FontWeight.Bold)
                    Text(text = food, fontSize = 11.sp, color = TextActiveWhite, lineHeight = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = BorderSlateDark, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(8.dp))

            // Expandable Daily Nutrition Schedule
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedSchedule = !expandedSchedule }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "View Clinical Pacing Schedule",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = WaterBlue
                )
                Icon(
                    imageVector = if (expandedSchedule) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "",
                    tint = WaterBlue,
                    modifier = Modifier.size(16.dp)
                )
            }

            AnimatedVisibility(
                visible = expandedSchedule,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 4.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BackgroundDark,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = diet.dailySchedule,
                            fontSize = 10.5.sp,
                            color = TextMutedGray,
                            lineHeight = 14.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}
