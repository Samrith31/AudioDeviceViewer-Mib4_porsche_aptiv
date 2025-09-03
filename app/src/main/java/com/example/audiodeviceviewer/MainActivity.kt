package com.example.audiodeviceviewer


import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.audiodeviceviewer.ui.theme.AudioDeviceViewerTheme


private const val TAG = "MainActivity"


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate called")
        setContent {
            Log.d(TAG, "Setting Compose content")
            AudioDeviceViewerTheme {
                Surface {
                    AppWithBottomBar()
                }
            }
        }
    }
}


@Composable
fun AppWithBottomBar() {
    val context = LocalContext.current
    Log.d(TAG, "Composing AppWithBottomBar")


    val carHelper = remember {
        Log.d(TAG, "Creating AasCarAudioManagerHelper")
        AasCarAudioManagerHelper(context)
    }


    var selectedIndex by remember { mutableStateOf(0) }


    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(CustomIcons.InputOutput, contentDescription = "Devices") },
                    label = { Text("Devices") },
                    selected = selectedIndex == 0,
                    onClick = {
                        Log.d(TAG, "Devices tab clicked")
                        selectedIndex = 0
                    }
                )
                NavigationBarItem(
                    icon = { Icon(CustomIcons.SpeakerIcon, contentDescription = "Zones") },
                    label = { Text("Zones") },
                    selected = selectedIndex == 1,
                    onClick = {
                        Log.d(TAG, "Zones tab clicked")
                        selectedIndex = 1
                    }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedIndex) {
                0 -> {
                    Log.d(TAG, "Displaying InputOutputScreen")
                    InputOutputScreen(context)
                }
                // 1 -> {
                //     Log.d(TAG, "Displaying AudioZoneScreen")
                //     AudioZoneScreen(carHelper)
                // }


                  1 -> {
                    Log.d(TAG, "Displaying AudioZoneScreen")
                    ZoneMediaPlayerScreen(context)
                }
            }
        }
    }
}
