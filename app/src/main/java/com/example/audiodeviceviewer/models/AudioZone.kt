package com.example.audiodeviceviewer.models

data class AudioZone(
    val name: String,
    val isPrimary: Boolean,
    val occupantZoneId: Int,
    val volumeGroups: List<VolumeGroup>,
    val displays: List<Int>
)

data class VolumeGroup(
    val devices: List<AudioDevice>
)

data class AudioDevice(
    val address: String,
    val contexts: List<String>
)
