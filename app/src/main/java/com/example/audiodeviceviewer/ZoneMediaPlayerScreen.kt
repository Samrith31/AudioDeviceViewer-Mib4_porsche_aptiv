package com.example.audiodeviceviewer

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Process
import android.util.Log
import android.widget.Toast
import android.car.Car
import android.car.media.CarAudioManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZoneMediaPlayerScreen(context: Context) {
    var isPlaying by remember { mutableStateOf(false) }
    var zoneId by remember { mutableIntStateOf(-1) }
    var totalZones by remember { mutableIntStateOf(0) }
    var availableZones by remember { mutableStateOf(listOf<Int>()) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var currentPosition by remember { mutableFloatStateOf(0f) }
    var duration by remember { mutableIntStateOf(0) }
    var volume by remember { mutableFloatStateOf(1f) }

    var car: Car? = null
    var carAudioManager: CarAudioManager? = null

    val glowColor = if (isPlaying) MaterialTheme.colorScheme.primary else Color.Gray
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    var focusRequest by remember { mutableStateOf<AudioFocusRequest?>(null) }

    // Zone dropdown state
    var zoneDropdownExpanded by remember { mutableStateOf(false) }
    var selectedZone by remember { mutableIntStateOf(zoneId) }

    val focusChangeListener = remember {
        AudioManager.OnAudioFocusChangeListener { focusChange ->
            when (focusChange) {
                AudioManager.AUDIOFOCUS_LOSS -> {
                    mediaPlayer?.pause()
                    isPlaying = false
                    Toast.makeText(context, "Playback stopped, another app is using audio", Toast.LENGTH_SHORT).show()
                }
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                    mediaPlayer?.pause()
                    isPlaying = false
                    Toast.makeText(context, "Playback paused temporarily", Toast.LENGTH_SHORT).show()
                }
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                    mediaPlayer?.setVolume(0.2f, 0.2f)
                }
                AudioManager.AUDIOFOCUS_GAIN -> {
                    mediaPlayer?.setVolume(volume, volume)
                }
            }
        }
    }

    // Car Setup
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            try {
                car = Car.createCar(context)
                while (car?.isConnected != true) {
                    delay(100)
                }
                val audioManagerCar = car?.getCarManager(CarAudioManager::class.java)
                carAudioManager = audioManagerCar
                audioManagerCar?.let { manager ->
                    val uid = Process.myUid()
                    zoneId = manager.getZoneIdForUid(uid)
                    selectedZone = zoneId
                    totalZones = manager.audioZoneIds.size
                    availableZones = manager.audioZoneIds.toList()
                }
            } catch (e: Exception) {
                Log.e("ZoneMediaPlayerScreen", "Error initializing Car Audio Manager", e)
            }
        }
    }

    // Playback position updater
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            mediaPlayer?.let {
                if (it.duration > 0) {
                    currentPosition = it.currentPosition.toFloat() / it.duration
                    duration = it.duration
                }
            }
            delay(1000)
        }
    }

    // Volume updater
    LaunchedEffect(volume) {
        mediaPlayer?.setVolume(volume, volume)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("CAR AUDIO", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)

        // Zone Info Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Current Zone", style = MaterialTheme.typography.titleMedium)
                Text("Zone ID: $zoneId", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Text("Total Zones: $totalZones", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

                // Dropdown zone selector
                
                    ExposedDropdownMenuBox(
                        expanded = zoneDropdownExpanded,
                        onExpandedChange = { zoneDropdownExpanded = !zoneDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = "Zone ID: $selectedZone",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Switch Zone") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = zoneDropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = zoneDropdownExpanded,
                            onDismissRequest = { zoneDropdownExpanded = false }
                        ) {
                            availableZones.forEach { zone ->
    DropdownMenuItem(
        text = { Text("Zone ID: $zone") },
        onClick = {
            zoneDropdownExpanded = false
            try {
                val uid = Process.myUid()
                Log.d("ZoneSwitch", "Attempting to switch to Zone ID: $zone for UID: $uid")
                carAudioManager?.setZoneIdForUid(uid, zone)
                Log.d("ZoneSwitch", "Successfully called setZoneIdForUid with Zone ID: $zone")
                zoneId = zone
                selectedZone = zone
                Toast.makeText(context, "Switched to Zone ID: $zone", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e("ZoneSwitch", "Error switching zone", e)
                Toast.makeText(context, "Failed to switch zone", Toast.LENGTH_SHORT).show()
            }
        }
    )
}

                        }
                    }
               
            }
        }

        // Player Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp),
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 8.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Now Playing", color = MaterialTheme.colorScheme.onSurface)
                Text("Powerhouse", color = MaterialTheme.colorScheme.primary)

                LinearProgressIndicator(
                    progress = currentPosition,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                IconButton(
                    onClick = {
                        if (mediaPlayer == null) {
                            mediaPlayer = MediaPlayer.create(context, R.raw.powerhouse)
                            duration = mediaPlayer?.duration ?: 0
                            mediaPlayer?.setVolume(volume, volume)
                        }
                        mediaPlayer?.let { player ->
                            if (player.isPlaying) {
                                player.pause()
                                isPlaying = false
                                focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
                                Toast.makeText(context, "Playback paused", Toast.LENGTH_SHORT).show()
                            } else {
                                focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                                    .setAudioAttributes(
                                        AudioAttributes.Builder()
                                            .setUsage(AudioAttributes.USAGE_MEDIA)
                                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                            .build()
                                    )
                                    .setOnAudioFocusChangeListener(focusChangeListener)
                                    .build()
                                val result = audioManager.requestAudioFocus(focusRequest!!)
                                if (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
                                    player.start()
                                    isPlaying = true
                                    Toast.makeText(context, "Playback started", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Audio focus not granted", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier.size(64.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = glowColor,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Volume: ${(volume * 100).toInt()}%", color = MaterialTheme.colorScheme.onSurface)
                    Slider(
                        value = volume,
                        onValueChange = {
                            volume = it
                            mediaPlayer?.setVolume(volume, volume)
                        },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                }

    

            }
        }
    }
}
