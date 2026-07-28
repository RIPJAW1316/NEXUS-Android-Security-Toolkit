package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import com.example.security.*
import kotlinx.coroutines.launch

// Color tokens for Cyber aesthetic
val SpaceCharcoal = Color(0xFF090B10)
val CyberDarkCard = Color(0xFF111422)
val NeonCyan = Color(0xFF00E5FF)
val NeonMagenta = Color(0xFFFF0055)
val CyberGold = Color(0xFFFFB300)
val SecureGreen = Color(0xFF00E676)
val DangerRed = Color(0xFFFF1744)
val TerminalGreen = Color(0xFF33FF33)
val SteelGray = Color(0xFF262C40)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NexusMainScreen(viewModel: NexusViewModel) {
    val state by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    // Infinite transition for radar pulsation
    val infiniteTransition = rememberInfiniteTransition(label = "RadarPulse")
    val radarPulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "radarPulse"
    )

    val scanningLineOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanningLine"
    )

    // Dynamic color depending on Secure Index
    val systemStatusColor = remember(state.hardeningScore) {
        when {
            state.hardeningScore >= 85 -> SecureGreen
            state.hardeningScore >= 60 -> CyberGold
            else -> DangerRed
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().background(SpaceCharcoal),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = com.example.R.drawable.ic_nexus_logo),
                            contentDescription = "Nexus Cyber Security Logo",
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.dp, NeonCyan, RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "NEXUS // CYBER SECURITY",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.5.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "DEVICE AUDITING & HARDENING SUITE",
                                color = NeonCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SpaceCharcoal,
                    titleContentColor = Color.White
                ),
                actions = {
                    IconButton(
                        onClick = { viewModel.startSecurityAudit() },
                        enabled = state.scanState != ScanState.SCANNING,
                        modifier = Modifier.testTag("action_refresh")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Rerun Audit Scan",
                            tint = if (state.scanState == ScanState.SCANNING) SteelGray else NeonCyan
                        )
                    }
                }
            )
        },
        containerColor = SpaceCharcoal
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(SpaceCharcoal)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ================= SHIELD HEALTH INDEX CIRCLE =================
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .drawBehind {
                        // Background concentric cyber radar rings
                        drawCircle(
                            color = NeonCyan.copy(alpha = 0.04f),
                            radius = size.minDimension / 2f
                        )
                        drawCircle(
                            color = NeonCyan.copy(alpha = 0.12f),
                            radius = size.minDimension * 0.42f,
                            style = Stroke(
                                width = 3f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 15f), 0f)
                            )
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                // Spinning scanner overlay during scanning state
                if (state.scanState == ScanState.SCANNING) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(radarPulseScale)
                            .drawBehind {
                                drawCircle(
                                    color = DangerRed.copy(alpha = 0.05f),
                                    style = Stroke(width = 16f)
                                )
                            }
                    )
                }

                // Core Gauge Circle
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(CyberDarkCard)
                        .border(
                            2.dp,
                            Brush.sweepGradient(
                                listOf(
                                    systemStatusColor,
                                    systemStatusColor.copy(alpha = 0.2f),
                                    systemStatusColor
                                )
                            ),
                            RoundedCornerShape(100.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${state.hardeningScore}%",
                            color = systemStatusColor,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = (-1).sp
                        )
                        Text(
                            text = state.securityStatusLabel,
                            color = systemStatusColor.copy(alpha = 0.82f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.5.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ================= SCANNERS COMMAND DECK =================
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CyberDarkCard),
                border = BorderStroke(1.dp, SteelGray)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = state.statusText,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (state.scanState == ScanState.SCANNING) {
                        LinearProgressIndicator(
                            progress = { state.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = NeonCyan,
                            trackColor = SteelGray,
                        )
                    } else {
                        Button(
                            onClick = { viewModel.startSecurityAudit() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("scan_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "INITIALIZE RECURSIVE CYBER SCANS",
                                color = SpaceCharcoal,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                letterSpacing = 1.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            // ================= CUSTOM LEVEL CONTROL PANELS (TABS) =================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = listOf(
                    "OVERVIEW" to 0,
                    "SYS INTEGRITY" to 1,
                    "APPS (AV)" to 2,
                    "SUITE SOCKETS" to 3,
                    "EXPOSED FILES" to 4,
                    "LIVE CONSOLE" to 5,
                    "SECURITY HUB" to 6,
                    "AV SHIELDS" to 7
                )
                tabs.forEach { (title, idx) ->
                    val isSelected = state.activeTab == idx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) NeonCyan else CyberDarkCard)
                            .border(1.dp, if (isSelected) NeonCyan else SteelGray, RoundedCornerShape(6.dp))
                            .clickable { viewModel.selectTab(idx) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("tab_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = title,
                                color = if (isSelected) SpaceCharcoal else Color.LightGray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 0.5.sp
                            )
                            
                            // Warning badging for tabs containing vulnerable/quarantined items
                            val badgeCount = when (idx) {
                                1 -> state.systemVulnerabilities.count { it.isVulnerable }
                                2 -> state.scannedApps.count { (it.riskLevel == Severity.HIGH || it.riskLevel == Severity.CRITICAL) && !state.quarantinedApps.any { q -> q.packageName == it.packageName } }
                                3 -> state.portResults.count { port -> port.isOpen }
                                4 -> state.fileVulnerabilities.count { file -> file.isVulnerable }
                                7 -> state.quarantinedApps.size
                                else -> 0
                            }
                            if (badgeCount > 0) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) SpaceCharcoal else if (idx == 7) NeonMagenta else DangerRed),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$badgeCount",
                                        color = if (isSelected) NeonCyan else Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = SteelGray, thickness = 1.dp, modifier = Modifier.padding(bottom = 16.dp))

            // ================= SECTOR VIEWS LAYER =================
            when (state.activeTab) {
                0 -> {
                    OverviewSectorView(
                        state = state,
                        onNavigateToTab = { viewModel.selectTab(it) },
                        onBatchFix = {
                            viewModel.applyBatchHardening { intent ->
                                try { context.startActivity(intent) } catch (e: Exception) {}
                            }
                        }
                    )
                }
                1 -> SystemSectorView(state = state, onSelectVulnerability = { viewModel.selectVulnerability(it) })
                2 -> AppsAVSectorView(state = state, onSelectApp = { viewModel.selectApp(it) })
                3 -> SocketSectorView(state = state)
                4 -> FilesSectorView(state = state, onSelectVulnerability = { viewModel.selectVulnerability(it) })
                5 -> LiveConsoleSectorView(state = state, onClear = { viewModel.clearLogConsole() })
                6 -> SecurityHubSectorView()
                7 -> AntivirusSuiteSectorView(state = state, viewModel = viewModel)
            }
        }
    }

    // ================= DYNAMIC EXPANDABLE INFO BOTTOM SHEETS / DRAWER =================
    state.selectedVulnerability?.let { vul_item ->
        AlertDialog(
            onDismissRequest = { viewModel.selectVulnerability(null) },
            confirmButton = {
                TextButton(onClick = { viewModel.selectVulnerability(null) }) {
                    Text("CLOSE SYSTEM DEFENSE LOGS", color = NeonCyan, fontFamily = FontFamily.Monospace)
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CyberIconIndicatorSquare(severity = vul_item.severity)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = vul_item.title,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SimpleInfoBlock(title = "SECTOR DEFINED", value = vul_item.category.label)
                    SimpleInfoBlock(title = "DETECTED VECTOR", value = vul_item.valueDetected, valueColor = if (vul_item.isVulnerable) DangerRed else SecureGreen)
                    SimpleInfoBlock(title = "TECHNICAL ANALYSIS", value = vul_item.description)
                    
                    // Attack vector scenario explainer
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SpaceCharcoal),
                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "► SUSPECTED ATTACK SCENARIO:",
                                color = DangerRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = vul_item.attackScenario,
                                color = Color.LightGray,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    SimpleInfoBlock(title = "HARDENING ACTION PLANS", value = vul_item.remediation, valueColor = SecureGreen)
                    
                    if (vul_item.isVulnerable) {
                        Button(
                            onClick = {
                                viewModel.applyRemediation(vul_item.id) { intent ->
                                    try { context.startActivity(intent) } catch (e: Exception) {}
                                }
                                viewModel.selectVulnerability(null)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonMagenta),
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                        ) {
                            Text("RUN HARDENING REPAIR", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                        }
                    }
                    
                    Button(
                        onClick = {
                            clipboardManager.setText(AnnotatedString("Defensive Hardening Plan: ${vul_item.title}\nRemediation Actions Required:\n${vul_item.remediation}"))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SteelGray),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        Text("COPY VEX ATTACK REPLAY STRATEGY", color = Color.White, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            },
            containerColor = CyberDarkCard,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.border(1.dp, SteelGray, RoundedCornerShape(12.dp))
        )
    }

    state.selectedApp?.let { app_item ->
        AlertDialog(
            onDismissRequest = { viewModel.selectApp(null) },
            confirmButton = {
                TextButton(onClick = { viewModel.selectApp(null) }) {
                    Text("CLOSE AV SHIELD REPORT", color = NeonCyan, fontFamily = FontFamily.Monospace)
                }
            },
            title = {
                Text(
                    text = app_item.label,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SimpleInfoBlock(title = "PACKAGE PROFILE", value = app_item.packageName)
                    SimpleInfoBlock(
                        title = "DYNAMIC RISK THREAT SCORE",
                        value = "${app_item.riskScore}% (${app_item.riskLevel.label})",
                        valueColor = if (app_item.riskScore >= 75) DangerRed else if (app_item.riskScore >= 45) CyberGold else SecureGreen
                    )
                    SimpleInfoBlock(title = "COMPATIBLE targetSdkVersion", value = "${app_item.targetSdk}")
                    SimpleInfoBlock(title = "MODULE ORIENTATION", value = if (app_item.isSystemApp) "System Firmware pre-load" else "User Sideload / Store Partition")

                    Text(
                        text = "REQUESTED HIGH-RISK PERMISSIONS:",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    if (app_item.highRiskPermissions.isEmpty()) {
                        Text(
                            text = "No suspected toxic combinations recognized.",
                            color = SecureGreen,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    } else {
                        app_item.highRiskPermissions.forEach { permission ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(SpaceCharcoal)
                                    .border(1.dp, SteelGray, RoundedCornerShape(4.dp))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(DangerRed)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = permission,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "HIGH RISK",
                                    color = DangerRed,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "AV Remediation: Highlighted high-risk parameters suggest this app is capable of reading SMS arrays, accessing real-time microphone grids, or launching remote process hooks on this device.",
                        color = Color.LightGray,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    
                    Spacer(modifier = Modifier.height(14.dp))
                    val isQuarantined = state.quarantinedApps.any { it.packageName == app_item.packageName }
                    Button(
                        onClick = {
                            if (isQuarantined) {
                                viewModel.restoreAppFromQuarantine(app_item)
                            } else {
                                viewModel.quarantineApp(app_item)
                            }
                            viewModel.selectApp(null) // Dismiss modal
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isQuarantined) SecureGreen else DangerRed
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(42.dp)
                    ) {
                        Text(
                            text = if (isQuarantined) "RELEASE FROM SEQUESTERED QUARANTINE" else "SECURE: QUARANTINE SUSPECTED THREAT",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            },
            containerColor = CyberDarkCard,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.border(1.dp, SteelGray, RoundedCornerShape(12.dp))
        )
    }
}

// ================= SHIELD DRAWING BRUSH =================
@Composable
fun CyberShieldCanvas(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.5f, h * 0.1f)
            lineTo(w * 0.85f, h * 0.2f)
            lineTo(w * 0.85f, h * 0.55f)
            quadraticTo(w * 0.85f, h * 0.85f, w * 0.5f, h * 0.95f)
            quadraticTo(w * 0.15f, h * 0.85f, w * 0.15f, h * 0.55f)
            lineTo(w * 0.15f, h * 0.2f)
            close()
        }
        drawPath(path = path, color = color, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
        drawPath(path = path, color = color.copy(alpha = 0.15f))
    }
}

@Composable
fun CyberIconIndicatorSquare(severity: Severity) {
    val color = when (severity) {
        Severity.SAFE -> SecureGreen
        Severity.LOW -> CyberGold
        Severity.MEDIUM -> CyberGold
        Severity.HIGH -> DangerRed
        Severity.CRITICAL -> DangerRed
    }
    Box(
        modifier = Modifier
            .size(14.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(color)
    )
}

@Composable
fun SimpleInfoBlock(
    title: String,
    value: String,
    valueColor: Color = Color.LightGray
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title.uppercase(),
            color = NeonCyan,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            color = valueColor,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            lineHeight = 15.sp
        )
    }
}

// ================= SUB-SECTOR: OVERVIEW =================
@Composable
fun OverviewSectorView(
    state: NexusUiState,
    onNavigateToTab: (Int) -> Unit,
    onBatchFix: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Threat alert flash banner
        val hasFailed = state.totalVulnerabilitiesCount > 0
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (hasFailed) DangerRed.copy(alpha = 0.08f) else SecureGreen.copy(alpha = 0.08f)
            ),
            border = BorderStroke(
                1.dp,
                if (hasFailed) DangerRed.copy(alpha = 0.4f) else SecureGreen.copy(alpha = 0.4f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (hasFailed) DangerRed.copy(alpha = 0.2f) else SecureGreen.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (hasFailed) Icons.Default.Warning else Icons.Default.Check,
                        contentDescription = "Nexus State Indicator",
                        tint = if (hasFailed) DangerRed else SecureGreen
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = if (hasFailed) "VULNERABILITIES EXPOSED" else "HARDENING SYSTEM SAFE",
                        color = if (hasFailed) DangerRed else SecureGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = if (hasFailed) "${state.totalVulnerabilitiesCount} architectural configurations require secure hardening." else "All layers are shielded conforming to sandboxed parameters.",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 13.sp
                    )
                }
            }
        }

        // Overview Analytics Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatAuditBox(
                title = "SYSTEM SEC",
                value = "${state.systemVulnerabilities.count { it.isVulnerable }} Fail",
                subtext = "Configurations Checks",
                color = if (state.systemVulnerabilities.any { it.isVulnerable }) DangerRed else SecureGreen,
                modifier = Modifier.weight(1f).clickable { onNavigateToTab(1) }
            )
            StatAuditBox(
                title = "APPS (AV)",
                value = "${state.scannedApps.count { it.riskLevel == Severity.HIGH }} Flag",
                subtext = "Permissions Threat",
                color = if (state.scannedApps.any { it.riskLevel == Severity.HIGH }) CyberGold else SecureGreen,
                modifier = Modifier.weight(1f).clickable { onNavigateToTab(2) }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatAuditBox(
                title = "PORT SEC",
                value = "${state.portResults.count { it.isOpen }} Open",
                subtext = "Background Sockets",
                color = if (state.portResults.any { it.isOpen }) DangerRed else SecureGreen,
                modifier = Modifier.weight(1f).clickable { onNavigateToTab(3) }
            )
            StatAuditBox(
                title = "EXPOSURES",
                value = "${state.fileVulnerabilities.count { it.isVulnerable }} Leak",
                subtext = "Directory Leakages",
                color = if (state.fileVulnerabilities.any { it.isVulnerable }) DangerRed else SecureGreen,
                modifier = Modifier.weight(1f).clickable { onNavigateToTab(4) }
            )
        }

        // Professional overview advice
        Card(
            colors = CardDefaults.cardColors(containerColor = CyberDarkCard),
            border = BorderStroke(1.dp, SteelGray),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "NEXUS DEFENSIVE GUIDELINE",
                    color = NeonCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Nexus audits layers to ensure proper sandboxing. Ensure USB debugging is deactivated and verify installed permissions to establish premium cyber protection.",
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 15.sp
                )
            }
        }

        if (hasFailed) {
            Button(
                onClick = onBatchFix,
                colors = ButtonDefaults.buttonColors(containerColor = NeonMagenta),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("batch_harden_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Build,
                        contentDescription = "Harden",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "BATCH HARDEN & RESOLVE VECTOR THREATS",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

@Composable
fun StatAuditBox(
    title: String,
    value: String,
    subtext: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = CyberDarkCard),
        border = BorderStroke(1.dp, SteelGray)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                color = Color.LightGray,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = value,
                color = color,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = subtext,
                color = Color.Gray,
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 10.sp
            )
        }
    }
}

// ================= SUB-SECTOR: SYSTEMS =================
@Composable
fun SystemSectorView(
    state: NexusUiState,
    onSelectVulnerability: (VulnerabilityPoint) -> Unit
) {
    if (state.systemVulnerabilities.isEmpty()) {
        BlankScanPrompt(title = "System Modules Idle", desc = "Start cyber audit scanners above to analyze platform, kernel, lock systems & ADB state interfaces.")
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "SYSTEM & INTEGRITY RECOVERY LOGS:",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.5.sp
            )
            state.systemVulnerabilities.forEach { point ->
                VulnerabilityRowCard(point = point, onClick = { onSelectVulnerability(point) })
            }
        }
    }
}

// ================= SUB-SECTOR: APPS AV =================
@Composable
fun AppsAVSectorView(
    state: NexusUiState,
    onSelectApp: (ScannedApp) -> Unit
) {
    if (state.scannedApps.isEmpty()) {
        BlankScanPrompt(title = "Antivirus Modules Idle", desc = "Initialize recursive analysis. Nexus will dissect installed app manifests to flags malicious permissions associations.")
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "ANTIVIRUS MALICIOUS PERMISSIONS SHIELD:",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.5.sp
            )
            
            // Highlight list of high-threat applications
            val highRiskApps = state.scannedApps.filter { it.riskLevel == Severity.HIGH || it.riskLevel == Severity.CRITICAL }
            val cleanApps = state.scannedApps.filter { it.riskLevel != Severity.HIGH && it.riskLevel != Severity.CRITICAL }

            if (highRiskApps.isNotEmpty()) {
                Text(
                    text = "► SUSPECTED EXPOSURES (${highRiskApps.size}):",
                    color = DangerRed,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                highRiskApps.forEach { app ->
                    AppAVRowCard(app = app, onClick = { onSelectApp(app) })
                }
            }

            if (cleanApps.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "► SHIELDED SECURE PACKAGES (${cleanApps.size}):",
                    color = SecureGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                cleanApps.forEach { app ->
                    AppAVRowCard(app = app, onClick = { onSelectApp(app) })
                }
            }
        }
    }
}

// ================= SUB-SECTOR: SOCKETS =================
@Composable
fun SocketSectorView(state: NexusUiState) {
    if (state.portResults.isEmpty()) {
        BlankScanPrompt(title = "Socket Listeners Idle", desc = "Initialize scans to probe dynamic loopback ports representing vulnerable open backdoors.")
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "LOCAL PORTS SOCKET AUDIT REPORT:",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.5.sp
            )
            state.portResults.forEach { portItem ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CyberDarkCard),
                    border = BorderStroke(1.dp, if (portItem.isOpen) DangerRed.copy(alpha = 0.6f) else SteelGray)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (portItem.isOpen) DangerRed.copy(alpha = 0.2f) else SteelGray.copy(alpha = 0.4f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${portItem.port}",
                                color = if (portItem.isOpen) DangerRed else Color.LightGray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = portItem.service,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = portItem.description,
                                color = Color.Gray,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 11.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (portItem.isOpen) DangerRed.copy(alpha = 0.2f) else SecureGreen.copy(alpha = 0.2f))
                                .border(1.dp, if (portItem.isOpen) DangerRed else SecureGreen, RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (portItem.isOpen) "EXPOSED" else "SHIELDED",
                                color = if (portItem.isOpen) DangerRed else SecureGreen,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}

// ================= SUB-SECTOR: FILES =================
@Composable
fun FilesSectorView(
    state: NexusUiState,
    onSelectVulnerability: (VulnerabilityPoint) -> Unit
) {
    if (state.fileVulnerabilities.isEmpty()) {
        BlankScanPrompt(title = "Directory Index Monitor Idle", desc = "Nexus scan checks public SD memory directories to flags unencrypted DB credentials leaks.")
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "EXPOSED DIRECTORIES ANALYSIS:",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.5.sp
            )
            state.fileVulnerabilities.forEach { point ->
                VulnerabilityRowCard(point = point, onClick = { onSelectVulnerability(point) })
            }
        }
    }
}

// ================= SUB-SECTOR: LIVE CONSOLE =================
@Composable
fun LiveConsoleSectorView(state: NexusUiState, onClear: () -> Unit) {
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Automatically scroll console down upon log updates
    LaunchedEffect(state.consoleLogs.size) {
        if (state.consoleLogs.isNotEmpty()) {
            lazyListState.animateScrollToItem(state.consoleLogs.size - 1)
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "REAL-TIME ENGINE TELEMETRY SHELL:",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "CLEAR LOGS",
                color = NeonCyan,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                    .clickable { onClear() }
                    .padding(4.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black)
                .border(1.dp, SteelGray, RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) {
            if (state.consoleLogs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "CONSOLE STANDBY. ACTIVATE RUN TO INJECT LOG STREAM.",
                        color = Color.DarkGray,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    state = lazyListState,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.consoleLogs) { log ->
                        val logColor = when (log.level) {
                            "WARN" -> CyberGold
                            "ALERT" -> DangerRed
                            "SUCCESS" -> SecureGreen
                            else -> Color.LightGray
                        }
                        Text(
                            text = "[${log.timestamp}] [${log.level}] ${log.message}",
                            color = logColor,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 13.sp
                        )
                    }
                }
            }
        }
    }
}

// ================= COMMON COMPOSABLE ASSETS =================
@Composable
fun BlankScanPrompt(title: String, desc: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SteelGray.copy(alpha = 0.3f))
                .border(1.dp, SteelGray, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search Radar Probe",
                tint = NeonCyan
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = desc,
            color = Color.Gray,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp),
            lineHeight = 14.sp
        )
    }
}

@Composable
fun VulnerabilityRowCard(
    point: VulnerabilityPoint,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = CyberDarkCard),
        border = BorderStroke(1.dp, if (point.isVulnerable) DangerRed.copy(alpha = 0.6f) else SteelGray)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (point.isVulnerable) DangerRed else SecureGreen)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = point.title,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = point.valueDetected,
                    color = if (point.isVulnerable) DangerRed else SecureGreen,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (point.isVulnerable) DangerRed.copy(alpha = 0.2f) else SecureGreen.copy(alpha = 0.2f))
                    .border(1.dp, if (point.isVulnerable) DangerRed else SecureGreen, RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (point.isVulnerable) "VULN REVEAL" else "SECURED",
                    color = if (point.isVulnerable) DangerRed else SecureGreen,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun AppAVRowCard(
    app: ScannedApp,
    onClick: () -> Unit
) {
    val isRisk = app.riskLevel == Severity.HIGH || app.riskLevel == Severity.CRITICAL
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = CyberDarkCard),
        border = BorderStroke(1.dp, if (isRisk) DangerRed.copy(alpha = 0.6f) else SteelGray)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isRisk) DangerRed.copy(alpha = 0.15f) else SecureGreen.copy(alpha = 0.15f))
                    .border(1.dp, if (isRisk) DangerRed else SecureGreen, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = app.label.take(2).uppercase(),
                    color = if (isRisk) DangerRed else SecureGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.label,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.packageName,
                    color = Color.Gray,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val isVerified = app.riskScore == 0
                    Icon(
                        imageVector = if (isVerified) Icons.Default.CheckCircle else Icons.Default.Info,
                        contentDescription = "Provenance Status",
                        tint = if (isVerified) SecureGreen else CyberGold,
                        modifier = Modifier.size(10.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = app.installSource,
                        color = if (isVerified) SecureGreen.copy(alpha = 0.8f) else Color.Gray,
                        fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isRisk) DangerRed.copy(alpha = 0.2f) else SecureGreen.copy(alpha = 0.2f))
                        .border(1.dp, if (isRisk) DangerRed else SecureGreen, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${app.riskScore}% RISK",
                        color = if (isRisk) DangerRed else SecureGreen,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                if (app.highRiskPermissions.isNotEmpty()) {
                    Text(
                        text = "${app.highRiskPermissions.size} Dangerous perms",
                        color = Color.Gray,
                        fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
fun SecurityHubSectorView() {
    val clipboardManager = LocalClipboardManager.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(NeonCyan.copy(alpha = 0.08f))
                .border(1.dp, NeonCyan.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                .padding(16.dp)
        ) {
            Column {
                Text(
                    text = "NEXUS // COGNITIVE HARDENING HUB",
                    color = NeonCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "This sector acts as a complete knowledge repository for both standard users and advanced security analysts. Understand exactly how the Nexus audit engine works and how to resolve potential risks safely.",
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 16.sp
                )
            }
        }

        // Section 1: Simplified Guide (For Everyone / Non-Technical Users)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CyberDarkCard)
                .border(1.dp, SteelGray, RoundedCornerShape(8.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(NeonMagenta.copy(alpha = 0.15f))
                        .border(1.dp, NeonMagenta, RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("👋", fontSize = 10.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ACCESSIBLE OVERVIEW (EVERYONE)",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Most mobile protection applications feel overly technical and sound constant alarms. Nexus has been designed with complete structural simplification in mind:",
                color = Color.Gray,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 15.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            val simplifiedPoints = listOf(
                "Secure Hardening Index" to "A single rating (0% to 100%) showing how well-defended your device configuration is based on local tests.",
                "Why System Integrity Matters" to "Standard devices leave testing switches active. Keeping developer options and USB debugging off protects your device from unauthorized physical connections.",
                "The Safe Sideload Rule" to "Instead of complaining about secure official apps (like YouTube accessing camera), the engine screens app originators automatically. Verified downloads receive 0% risk ratings instantly."
            )

            simplifiedPoints.forEach { (q, a) ->
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(
                        text = "▶ $q",
                        color = CyberGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = a,
                        color = Color.LightGray,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 15.sp,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }

        // Section 2: Technical Specifications (For Advanced Users)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CyberDarkCard)
                .border(1.dp, SteelGray, RoundedCornerShape(8.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(SecureGreen.copy(alpha = 0.15f))
                        .border(1.dp, SecureGreen, RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("⚡", fontSize = 10.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ENGINE SPECIFICATION (ADVANCED)",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Nexus uses structured zero-trust validation algorithms to assess vulnerabilities locally without external network dependencies:",
                color = Color.Gray,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 15.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.3f))
                    .border(1.dp, SteelGray, RoundedCornerShape(6.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = "Secure Index = Max( 5%, 100% -\n  Sum(SYS_VULN * 25) -\n  Sum(PORT_VULN * 15) -\n  Sum(FILE_VULN * 20) -\n  Sum(APP_VULN * 15)\n)",
                    color = TerminalGreen,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "1. LOCAL LOOPBACK SNOOPING: Scans loopback addresses (ports 4000 to 9000) to find active background service listeners binder policies.\n\n2. PRIVACY BUFFER DISCOVERY: Iterates private sandboxed spaces (cache, files) to find unencrypted log remnants (e.g. JSON configs).\n\n3. VERIFIED APP PROVENANCE: Reads application signatures and origin metadata. Applications installed via 'com.android.vending' (Google Play) are designated completely secure.",
                color = Color.LightGray,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 15.sp
            )
        }

        // Section 3: Whitepaper Copy Widget
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(NeonMagenta.copy(alpha = 0.05f))
                .border(1.dp, NeonMagenta.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "📥 GET THE FULL PUBLICATION WHITEPAPER",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "A ready-to-print HTML paper 'NEXUS_EXECUTIVE_WHITEPAPER.html' has been written to the root directory. Drag it into any browser, and print/save to PDF (Ctrl+P) to generate an elegant executive document immediately.",
                color = Color.Gray,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center,
                lineHeight = 13.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    val brief = """
                        NEXUS // ZERO-TRUST ENTERPRISE MOBILE PROTECTION SUITE
                        =====================================================
                        Audits system configs, live TCP sockets, and private file storage locally.
                        whitelists trusted signature origin (Google Play / Firmware OEM).
                        Batch Hardens active exposures with single action.
                        
                        Download 'NEXUS_EXECUTIVE_WHITEPAPER.html' of this codebase to save as PDF.
                    """.trimIndent()
                    clipboardManager.setText(AnnotatedString(brief))
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonMagenta),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = "COPY BRIEF SUMMARY TRACE",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun AntivirusSuiteSectorView(state: NexusUiState, viewModel: NexusViewModel) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Active Status Card with dynamic definitions loading indicator
        Card(
            colors = CardDefaults.cardColors(containerColor = CyberDarkCard),
            border = BorderStroke(1.dp, SteelGray),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "NEXUS DEFENSE LABS DATAFEED",
                            color = NeonCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Active Signatures: ${String.format("%,d", state.virusSignatureCount)} definitions",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    if (state.isUpdatingSignatures) {
                        CircularProgressIndicator(
                            color = NeonCyan,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Button(
                            onClick = { viewModel.checkSignatureUpdates() },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan.copy(alpha = 0.12f)),
                            border = BorderStroke(1.dp, NeonCyan),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "CHECK UPDATE",
                                color = NeonCyan,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LAST VIRUS BANK SYNC DATE:",
                        color = Color.Gray,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = state.lastUpdateDate,
                        color = Color.LightGray,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Active Protection Shields
        Card(
            colors = CardDefaults.cardColors(containerColor = CyberDarkCard),
            border = BorderStroke(1.dp, SteelGray),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "ACTIVE DEFENSIVE INTERFACERS:",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.5.sp
                )

                // Shield 1: Real-time file system shield
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (state.realTimeFileShield) SecureGreen.copy(alpha = 0.12f) else DangerRed.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (state.realTimeFileShield) Icons.Default.Check else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (state.realTimeFileShield) SecureGreen else DangerRed,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Real-Time File Shield",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Continuously interrogates storage",
                                color = Color.Gray,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    Button(
                        onClick = { viewModel.toggleRealTimeFileShield() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.realTimeFileShield) SecureGreen.copy(alpha = 0.12f) else DangerRed.copy(alpha = 0.12f)
                        ),
                        border = BorderStroke(1.dp, if (state.realTimeFileShield) SecureGreen else DangerRed),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (state.realTimeFileShield) "ACTIVE" else "MUTED",
                            color = if (state.realTimeFileShield) SecureGreen else DangerRed,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                HorizontalDivider(color = SteelGray.copy(alpha = 0.5f), thickness = 1.dp)

                // Shield 2: Web Exploit Safeguard
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (state.webExploitShield) SecureGreen.copy(alpha = 0.12f) else DangerRed.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (state.webExploitShield) Icons.Default.Lock else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (state.webExploitShield) SecureGreen else DangerRed,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Web Exploit Safeguard",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Screens local sockets & malicious links",
                                color = Color.Gray,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    Button(
                        onClick = { viewModel.toggleWebExploitShield() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.webExploitShield) SecureGreen.copy(alpha = 0.12f) else DangerRed.copy(alpha = 0.12f)
                        ),
                        border = BorderStroke(1.dp, if (state.webExploitShield) SecureGreen else DangerRed),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (state.webExploitShield) "ENFORCED" else "UNGUARDED",
                            color = if (state.webExploitShield) SecureGreen else DangerRed,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                HorizontalDivider(color = SteelGray.copy(alpha = 0.5f), thickness = 1.dp)

                // Heuristic Engine Level Multi-selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "HEURISTIC ENGINE RECURSIVENESS DIAL:",
                        color = Color.LightGray,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.5.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HeuristicsLevel.values().forEach { level ->
                            val isSelected = state.heuristicEngineLevel == level
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isSelected) NeonCyan.copy(alpha = 0.15f) else SpaceCharcoal)
                                    .border(1.dp, if (isSelected) NeonCyan else SteelGray, RoundedCornerShape(4.dp))
                                    .clickable { viewModel.setHeuristicsEngineLevel(level) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = level.name,
                                        color = if (isSelected) NeonCyan else Color.Gray,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = when(level) {
                                            HeuristicsLevel.STANDARD -> "FAST"
                                            HeuristicsLevel.AGGRESSIVE -> "MEDIUM"
                                            HeuristicsLevel.DEEP_ANALYSIS -> "AI SCAN"
                                        },
                                        color = if (isSelected) Color.White else Color.DarkGray,
                                        fontSize = 7.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quarantine Vault Sector
        Card(
            colors = CardDefaults.cardColors(containerColor = CyberDarkCard),
            border = BorderStroke(1.dp, SteelGray),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(NeonMagenta.copy(alpha = 0.15f))
                                .border(1.dp, NeonMagenta, RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = NeonMagenta,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "SECURE SANDBOX QUARANTINE VAULT",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (state.quarantinedApps.isEmpty()) SteelGray else NeonMagenta)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${state.quarantinedApps.size} ISOLATED",
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (state.quarantinedApps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, SteelGray.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                            .background(SpaceCharcoal.copy(alpha = 0.3f))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "VAULT CLEAR",
                                color = Color.Gray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "No active threats are currently isolated.",
                                color = Color.DarkGray,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.quarantinedApps.forEach { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(SpaceCharcoal)
                                    .border(1.dp, DangerRed.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.label,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = app.packageName,
                                        color = DangerRed,
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Button(
                                    onClick = { viewModel.restoreAppFromQuarantine(app) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SteelGray),
                                    shape = RoundedCornerShape(4.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text(
                                        text = "RELEASE",
                                        color = Color.LightGray,
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace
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
