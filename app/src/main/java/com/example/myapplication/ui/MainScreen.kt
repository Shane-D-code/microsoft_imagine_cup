package com.example.myapplication.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.accessibility.AccessibilityManager
import com.example.myapplication.model.SOSStatus
import com.example.myapplication.viewmodel.AlertViewModel
import com.example.myapplication.viewmodel.SOSState
import com.example.myapplication.viewmodel.SOSViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    sosViewModel: SOSViewModel,
    alertViewModel: AlertViewModel,
    onNavigateToTimeline: () -> Unit,
    onNavigateToScanArea: () -> Unit,
    onNavigateToTrackLocation: () -> Unit,
    onNavigateToReportIncident: () -> Unit,
    accessibilityManager: AccessibilityManager? = null
) {
    val sosState by sosViewModel.sosState.collectAsState()
    var showSosDialog by remember { mutableStateOf(false) }
    var showConfirmationDialog by remember { mutableStateOf(false) }

    // Trigger vibration feedback when SOS dialog opens
    LaunchedEffect(showSosDialog) {
        if (showSosDialog) {
            accessibilityManager?.vibrate(AccessibilityManager.PATTERN_CONFIRM)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "SenseSafe",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = { /* Open settings */ }) {
                        Icon(Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { 
                    accessibilityManager?.vibrate(AccessibilityManager.PATTERN_CONFIRM)
                    accessibilityManager?.speak("SOS button pressed. Select your status.")
                    showSosDialog = true 
                },
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
                icon = {
                    Icon(
                        imageVector = Warning,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                },
                text = {
                    Text(
                        text = "SOS",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                expanded = true
            )
        }
    ) { paddingValues ->
        val currentSosState = sosState
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Quick Actions Section
            Text(
                text = "Quick Actions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    icon = CameraAlt,
                    title = "Scan Area",
                    description = "Detect exits & hazards",
                    onClick = { 
                        accessibilityManager?.vibrate(AccessibilityManager.PATTERN_CONFIRM)
                        accessibilityManager?.speak("Scanning surroundings")
                        onNavigateToScanArea()
                    },
                    modifier = Modifier.weight(1f),
                    backgroundColor = MaterialTheme.colorScheme.secondaryContainer
                )

                QuickActionCard(
                    icon = RecordVoiceOver,
                    title = "Voice Command",
                    description = "Speak for help",
                    onClick = { 
                        accessibilityManager?.vibrate(AccessibilityManager.PATTERN_CONFIRM)
                        accessibilityManager?.speak("Listening for voice commands")
                    },
                    modifier = Modifier.weight(1f),
                    backgroundColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Status Section
            Text(
                text = "Your Status",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )

            StatusCard(
                title = "Active Alerts",
                status = if (alertViewModel.hasActiveAlert()) "Alert Active" else "No Active Alerts",
                icon = if (alertViewModel.hasActiveAlert()) Notifications else CheckCircle,
                statusColor = if (alertViewModel.hasActiveAlert()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(12.dp))

            StatusCard(
                title = "SOS Status",
                status = when (currentSosState) {
                    is SOSState.Idle -> "Ready"
                    is SOSState.Loading -> "Sending..."
                    is SOSState.Success -> "Sent"
                    is SOSState.Error -> "Failed"
                },
                icon = when (currentSosState) {
                    is SOSState.Idle -> Shield
                    is SOSState.Loading -> HourglassEmpty
                    is SOSState.Success -> CheckCircle
                    is SOSState.Error -> Error
                },
                statusColor = when (currentSosState) {
                    is SOSState.Error -> MaterialTheme.colorScheme.error
                    is SOSState.Success -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.tertiary
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Navigation Cards
            Text(
                text = "Features",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )

            FeatureCard(
                icon = List,
                title = "Incident Timeline",
                description = "View your reported incidents",
                onClick = {
                    accessibilityManager?.vibrate(AccessibilityManager.PATTERN_CONFIRM)
                    accessibilityManager?.speak("Opening incident timeline")
                    onNavigateToTimeline()
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            FeatureCard(
                icon = Description,
                title = "Report Incident",
                description = "Report a new incident",
                onClick = {
                    accessibilityManager?.vibrate(AccessibilityManager.PATTERN_CONFIRM)
                    accessibilityManager?.speak("Opening incident report")
                    onNavigateToReportIncident()
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            FeatureCard(
                icon = LocationOn,
                title = "Track Location",
                description = "Share your location with responders",
                onClick = {
                    accessibilityManager?.vibrate(AccessibilityManager.PATTERN_CONFIRM)
                    accessibilityManager?.speak("Location tracking enabled")
                    onNavigateToTrackLocation()
                }
            )

            // Test Alert Button (for development)
            Spacer(modifier = Modifier.height(32.dp))
            OutlinedButton(
                onClick = { 
                    accessibilityManager?.vibrate(AccessibilityManager.PATTERN_DANGER)
                    alertViewModel.showTestAlert()
                    accessibilityManager?.speak("Test alert triggered")
                },
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(BugReport, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Test Alert (Dev)")
            }
        }
    }

    // SOS Status Selection Dialog
    if (showSosDialog) {
        AlertDialog(
            onDismissRequest = { showSosDialog = false },
            icon = {
                Icon(
                    Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = "Send SOS",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Select your current status:",
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SOSStatus.entries.forEach { status ->
                        Button(
                            onClick = {
                                accessibilityManager?.vibrate(AccessibilityManager.PATTERN_SOS)
                                accessibilityManager?.speak("Sending ${status.name} alert")
                                sosViewModel.sendSOS(status)
                                showSosDialog = false
                                showConfirmationDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = getStatusColor(status)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = getStatusIcon(status),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(status.name.replace("_", " "))
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { 
                    showSosDialog = false
                    accessibilityManager?.speak("SOS cancelled")
                }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Confirmation Dialog
    if (showConfirmationDialog) {
        val currentSosState = sosState
        when (currentSosState) {
            is SOSState.Loading -> {
                AlertDialog(
                    onDismissRequest = { showConfirmationDialog = false },
                    title = { Text("Sending SOS") },
                    text = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Please stay calm. Help is on the way.")
                        }
                    },
                    confirmButton = {}
                )
            }
            is SOSState.Success -> {
                AlertDialog(
                    onDismissRequest = { showConfirmationDialog = false },
                    icon = {
                        Icon(
                            CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                    },
                    title = { Text("SOS Sent Successfully") },
                    text = {
                        Column {
                            Text("Your SOS has been sent to emergency responders.")
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "SOS ID: ${currentSosState.sosId}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { 
                            showConfirmationDialog = false
                            accessibilityManager?.speak("SOS confirmation closed")
                        }) {
                            Text("OK")
                        }
                    }
                )
            }
            is SOSState.Error -> {
                AlertDialog(
                    onDismissRequest = { showConfirmationDialog = false },
                    icon = {
                        Icon(
                            Error,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp)
                        )
                    },
                    title = { Text("SOS Failed") },
                    text = { Text(currentSosState.message) },
                    confirmButton = {
                        TextButton(onClick = { showConfirmationDialog = false }) {
                            Text("OK")
                        }
                    }
                )
            }
            else -> {}
        }
    }
}

@Composable
fun QuickActionCard(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.surfaceVariant
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun StatusCard(
    title: String,
    status: String,
    icon: ImageVector,
    statusColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(statusColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = status,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun FeatureCard(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun getStatusIcon(status: SOSStatus): ImageVector {
    return when (status) {
        SOSStatus.IM_TRAPPED -> Block
        SOSStatus.IM_INJURED -> LocalHospital
        SOSStatus.I_NEED_HELP -> Help
        SOSStatus.IM_SAFE -> CheckCircle
    }
}

@Composable
private fun getStatusColor(status: SOSStatus): androidx.compose.ui.graphics.Color {
    return when (status) {
        SOSStatus.IM_TRAPPED -> MaterialTheme.colorScheme.error
        SOSStatus.IM_INJURED -> MaterialTheme.colorScheme.error
        SOSStatus.I_NEED_HELP -> MaterialTheme.colorScheme.secondary
        SOSStatus.IM_SAFE -> MaterialTheme.colorScheme.primary
    }
}
