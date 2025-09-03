package com.example.audiodeviceviewer

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun AudioZoneScreen(helper: AasCarAudioManagerHelper) {
    var zoneInfoList by remember { mutableStateOf<List<AasCarAudioManagerHelper.ZoneInfo>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        var timeout = 0
        while (!helper.isReady() && timeout < 100) {
            delay(100)
            timeout++
        }

        if (!helper.isReady()) {
            errorMessage = "CarAudioManager not ready after waiting."
            isLoading = false
            return@LaunchedEffect
        }

        try {
            zoneInfoList = helper.getZoneInfo()
            isLoading = false
        } catch (e: Exception) {
            errorMessage = "Failed to fetch audio zone info: ${e.localizedMessage}"
            isLoading = false
        }
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        Text("Car Audio Zones", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        when {
            isLoading -> {
                CircularProgressIndicator()
                Text("Loading car audio zones...", style = MaterialTheme.typography.bodyMedium)
            }
            errorMessage != null -> {
                Text("Error: $errorMessage", color = MaterialTheme.colorScheme.error)
            }
            zoneInfoList.isEmpty() -> {
                Text("No zones found.", style = MaterialTheme.typography.bodyMedium)
            }
            else -> {
                zoneInfoList.forEach { zone ->
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Zone ID: ${zone.zoneId}", style = MaterialTheme.typography.titleMedium)

                    zone.volumeGroups.forEach { group ->
                        Text("  Volume Group: ${group.groupId}", style = MaterialTheme.typography.bodyLarge)
                        group.contexts.forEach { context ->
                            Text("    Context: ${contextToString(context)}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

private fun contextToString(context: Int): String {
    return when (context) {
        0 -> "MUSIC (UNKNOWN)"
        1 -> "MEDIA"
        2 -> "NAVIGATION (ASSISTANCE_NAVIGATION_GUIDANCE)"
        3 -> "VOICE_COMMAND (ASSISTANT)"
        4 -> "CALL_RING (NOTIFICATION_RINGTONE)"
        5 -> "CALL (VOICE_COMMUNICATION)"
        6 -> "VOICE_COMM_SIGNALING"
        7 -> "ALARM"
        8 -> "NOTIFICATION"
        9 -> "NOTIFICATION_COMM_DELAYED"
        10 -> "NOTIFICATION_COMM_INSTANT"
        11 -> "NOTIFICATION_COMM_REQUEST"
        12 -> "SYSTEM_SOUND (ASSISTANCE_SONIFICATION)"
        13 -> "EMERGENCY"
        14 -> "SAFETY"
        15 -> "VEHICLE_STATUS"
        16 -> "ANNOUNCEMENT"
        17 -> "GAME"
        18 -> "ASSISTANCE_ACCESSIBILITY"
        else -> "UNKNOWN (Usage ID: $context)"
    }
}
