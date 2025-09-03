package com.example.audiodeviceviewer

import android.car.Car
import android.car.media.CarAudioManager
import android.content.Context
import android.util.Log

class AasCarAudioManagerHelper(context: Context) {

    private var car: Car? = null
    private var carAudioManager: CarAudioManager? = null

    init {
        try {
            Log.d("AasCarAudioHelper", "Initializing Car instance...")
            car = Car.createCar(context)
            

            // Polling until the car is connected
            Thread {
                Log.d("AasCarAudioHelper", "Waiting for Car to connect...")
                var waitCount = 0
                while (car?.isConnected != true && waitCount < 100) {
                    Thread.sleep(100)
                    waitCount++
                }

                if (car?.isConnected == true) {
                    try {
                        carAudioManager = car?.getCarManager(Car.AUDIO_SERVICE) as? CarAudioManager
                        Log.d("AasCarAudioHelper", "Connected to CarAudioManager successfully.")
                    } catch (e: Exception) {
                        Log.e("AasCarAudioHelper", "Failed to get CarAudioManager", e)
                    }
                } else {
                    Log.e("AasCarAudioHelper", "Car failed to connect in time.")
                }
            }.start()

        } catch (e: Exception) {
            Log.e("AasCarAudioHelper", "Error initializing Car", e)
        }
    }

    fun isReady(): Boolean {
        val ready = carAudioManager != null
        Log.d("AasCarAudioHelper", "CarAudioManager ready: $ready")
        return ready
    }

    fun getZoneInfo(): List<ZoneInfo> {
        val manager = carAudioManager
        if (manager == null) {
            Log.e("AasCarAudioHelper", "CarAudioManager is not ready.")
            return emptyList()
        }

        val zoneIds = manager.audioZoneIds
        Log.d("AasCarAudioHelper", "Found ${zoneIds.size} zone(s): ${zoneIds.toList()}")
        val zones = mutableListOf<ZoneInfo>()

        for (zoneId in zoneIds) {
            val volumeGroups = mutableListOf<VolumeGroupInfo>()
            val groupCount = manager.getVolumeGroupCount(zoneId)
            Log.d("AasCarAudioHelper", "Zone $zoneId has $groupCount volume groups.")

            for (i in 0 until groupCount) {
                val contexts = try {
                    manager.getUsagesForVolumeGroupId(zoneId, i)
                } catch (e: Exception) {
                    Log.w("AasCarAudioHelper", "Error getting contexts for group $i in zone $zoneId", e)
                    intArrayOf()
                }
                Log.d("AasCarAudioHelper", "Volume Group $i has contexts: ${contexts.joinToString()}")
                volumeGroups.add(VolumeGroupInfo(i, contexts.toList()))
            }
            zones.add(ZoneInfo(zoneId, volumeGroups))
        }

        Log.d("AasCarAudioHelper", "Returning zone info: ${zones.size} zones.")
        return zones
    }

    data class ZoneInfo(val zoneId: Int, val volumeGroups: List<VolumeGroupInfo>)
    data class VolumeGroupInfo(val groupId: Int, val contexts: List<Int>)
}
