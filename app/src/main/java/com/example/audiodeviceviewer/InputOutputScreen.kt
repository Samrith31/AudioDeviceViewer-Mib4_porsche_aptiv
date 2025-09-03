package com.example.audiodeviceviewer


import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun InputOutputScreen(context: Context) {
    val audioManager = remember {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    var outputDevices by remember { mutableStateOf(emptyList<AudioDeviceInfo>()) }
    var inputDevices by remember { mutableStateOf(emptyList<AudioDeviceInfo>()) }

    LaunchedEffect(Unit) {
        outputDevices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).toList()
        inputDevices = audioManager.getDevices(AudioManager.GET_DEVICES_INPUTS).toList()
        logDevices("Initial load", outputDevices, inputDevices)
    }

    DisposableEffect(Unit) {
        val callback = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(added: Array<out AudioDeviceInfo>) {
                outputDevices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).toList()
                inputDevices = audioManager.getDevices(AudioManager.GET_DEVICES_INPUTS).toList()
                logDevices("Devices Added", added.toList(), emptyList())
            }

            override fun onAudioDevicesRemoved(removed: Array<out AudioDeviceInfo>) {
                outputDevices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).toList()
                inputDevices = audioManager.getDevices(AudioManager.GET_DEVICES_INPUTS).toList()
                logDevices("Devices Removed", removed.toList(), emptyList())
            }
        }
        audioManager.registerAudioDeviceCallback(callback, Handler(Looper.getMainLooper()))
        onDispose {
            audioManager.unregisterAudioDeviceCallback(callback)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(20.dp)
    ) {
        Text(
            "MIB4",
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Text(
            "Audio Device Viewer",
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
            textAlign = TextAlign.Center
        )

        Text(
            "Output Devices",
            fontSize = 25.sp, fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(outputDevices) {
                DeviceCard(it)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Input Devices",
            fontSize = 25.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(inputDevices) {
                DeviceCard(it)
            }
        }
    }
}

@Composable
fun DeviceCard(device: AudioDeviceInfo) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Text(
                "Type: ${deviceTypeToString(device.type)}",
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "ID: ${device.id}",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
            Text(
                "Address: ${device.address ?: "N/A"}",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

fun deviceTypeToString(type: Int): String = when (type) {
    AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> "Built-in Earpiece"
    AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "Built-in Speaker"
    AudioDeviceInfo.TYPE_WIRED_HEADSET -> "Wired Headset"
    AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> "Wired Headphones"
    AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> "Bluetooth SCO"
    AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> "Bluetooth A2DP"
    AudioDeviceInfo.TYPE_HDMI -> "HDMI"
    AudioDeviceInfo.TYPE_DOCK -> "Dock"
    AudioDeviceInfo.TYPE_USB_ACCESSORY -> "USB Accessory"
    AudioDeviceInfo.TYPE_USB_DEVICE -> "USB Device"
    AudioDeviceInfo.TYPE_USB_HEADSET -> "USB Headset"
    AudioDeviceInfo.TYPE_TELEPHONY -> "Telephony"
    AudioDeviceInfo.TYPE_LINE_ANALOG -> "Line Analog"
    AudioDeviceInfo.TYPE_HDMI_ARC -> "HDMI ARC"
    AudioDeviceInfo.TYPE_HDMI_EARC -> "HDMI eARC"
    AudioDeviceInfo.TYPE_LINE_DIGITAL -> "Line Digital"
    AudioDeviceInfo.TYPE_FM -> "FM"
    AudioDeviceInfo.TYPE_AUX_LINE -> "Aux Line"
    AudioDeviceInfo.TYPE_IP -> "IP"
    AudioDeviceInfo.TYPE_BUS -> "Bus"
    AudioDeviceInfo.TYPE_HEARING_AID -> "Hearing Aid"
    AudioDeviceInfo.TYPE_BUILTIN_MIC -> "Built-in Mic"
    AudioDeviceInfo.TYPE_FM_TUNER -> "FM Tuner"
    AudioDeviceInfo.TYPE_TV_TUNER -> "TV Tuner"
    AudioDeviceInfo.TYPE_BUILTIN_SPEAKER_SAFE -> "Built-in Speaker (Safe)"
    AudioDeviceInfo.TYPE_REMOTE_SUBMIX -> "Remote Submix"
    AudioDeviceInfo.TYPE_BLE_HEADSET -> "BLE Headset"
    AudioDeviceInfo.TYPE_BLE_SPEAKER -> "BLE Speaker"
    AudioDeviceInfo.TYPE_BLE_BROADCAST -> "BLE Broadcast"
    AudioDeviceInfo.TYPE_DOCK_ANALOG -> "Dock Analog"
    else -> "Unknown Device (type=$type)"
}

fun logDevices(prefix: String, outputs: List<AudioDeviceInfo>, inputs: List<AudioDeviceInfo>) {
    outputs.forEach {
        Log.d("AudioDevices", "$prefix - Output Device: ${deviceTypeToString(it.type)} (type=${it.type}), id=${it.id}, address=${it.address ?: "N/A"}")
    }
    inputs.forEach {
        Log.d("AudioDevices", "$prefix - Input Device: ${deviceTypeToString(it.type)} (type=${it.type}), id=${it.id}, address=${it.address ?: "N/A"}")
    }
}
