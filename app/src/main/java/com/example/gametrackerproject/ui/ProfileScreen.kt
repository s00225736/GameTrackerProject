package com.example.gametrackerproject.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.gametrackerproject.ui.sensors.rememberAmbientLightLux
import com.example.gametrackerproject.worker.BacklogReminderWorker
import java.util.Locale

/**
 * Profile & Settings screen showing user stats, Dark Mode toggle,
 * live Ambient Light Sensor feedback, and WorkManager background task controls.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val allGames by viewModel.allGames.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()

    // Sensor 2: Ambient Light Sensor (lux) for low-light eye-comfort recommendation
    val (isLightSensorAvailable, currentLux) = rememberAmbientLightLux()
    val isLowLight = isLightSensorAvailable && currentLux >= 0f && currentLux < 40f

    // Observe WorkManager manual check status live
    val workInfos by WorkManager.getInstance(context)
        .getWorkInfosForUniqueWorkFlow(BacklogReminderWorker.UNIQUE_MANUAL_WORK_NAME)
        .collectAsState(initial = emptyList())
    val latestWork = workInfos.firstOrNull()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        BacklogReminderWorker.runImmediateCheck(context)
    }

    val playedCount = allGames.count { it.status.equals("Played", ignoreCase = true) }
    val backlogCount = allGames.count { it.status.equals("Backlog", ignoreCase = true) }
    val avgRating = if (allGames.isEmpty()) 0f else allGames.map { it.rating }.average().toFloat()

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Profile & Settings") }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Gaming Library Stats Card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Your Library Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    HorizontalDivider()
                    StatRow(label = "Total Games Logged", value = "${allGames.size}")
                    StatRow(label = "Completed (Played)", value = "$playedCount")
                    StatRow(label = "Backlog Queue", value = "$backlogCount")
                    StatRow(
                        label = "Average Rating",
                        value = String.format(Locale.US, "%.1f / 5.0", avgRating)
                    )
                }
            }

            // 2. Appearance & Ambient Light Sensor Card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Appearance & Light Sensor",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dark Mode",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Switch between light and dark themes",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isDarkTheme,
                            onCheckedChange = { viewModel.toggleTheme(it) }
                        )
                    }

                    HorizontalDivider()

                    if (!isLightSensorAvailable) {
                        Text(
                            text = "Ambient light sensor unavailable on this device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val luxDisplay = if (currentLux >= 0f) {
                            String.format(Locale.US, "%.0f lux", currentLux)
                        } else {
                            "Reading..."
                        }

                        Text(
                            text = "Room Brightness: $luxDisplay",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        if (isLowLight && !isDarkTheme) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Low-light environment detected ($luxDisplay). Dark Mode is recommended for eye comfort.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Button(onClick = { viewModel.toggleTheme(true) }) {
                                        Text("Switch to Dark Mode")
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = if (isDarkTheme) {
                                    "Dark Mode active — comfortable for low-light viewing."
                                } else {
                                    "Lighting is bright enough for Light Mode."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 3. WorkManager Background Backlog Reminder Card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Background Backlog Reminders",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "WorkManager checks your Backlog every 24 hours (when battery is not low) and posts a notification.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (latestWork != null) {
                        val stateLabel = latestWork.state.name
                        val outputMsg = latestWork.outputData.getString(BacklogReminderWorker.KEY_RESULT_MESSAGE)
                        val runTime = latestWork.outputData.getString(BacklogReminderWorker.KEY_LAST_RUN_TIME)

                        Text(
                            text = "Worker Status: $stateLabel" + if (runTime != null) " ($runTime)" else "",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (latestWork.state == WorkInfo.State.SUCCEEDED) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )

                        if (!outputMsg.isNullOrBlank()) {
                            Text(
                                text = outputMsg,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                BacklogReminderWorker.runImmediateCheck(context)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Run Backlog Check Now")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}