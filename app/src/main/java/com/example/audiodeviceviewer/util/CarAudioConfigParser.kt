package com.example.audiodeviceviewer.util



import android.content.Context
import com.example.audiodeviceviewer.models.AudioDevice
import com.example.audiodeviceviewer.models.AudioZone
import com.example.audiodeviceviewer.models.VolumeGroup
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

object CarAudioConfigParser {
    fun parse(context: Context): List<AudioZone> {
        val zones = mutableListOf<AudioZone>()

        val inputStream = context.assets.open("car_audio_configuration.xml")
        val factory = XmlPullParserFactory.newInstance()
        val parser = factory.newPullParser()
        parser.setInput(inputStream, null)

        var eventType = parser.eventType

        var currentZoneName: String? = null
        var currentIsPrimary = false
        var currentOccupantZoneId = 0

        var currentVolumeGroups = mutableListOf<VolumeGroup>()
        var currentDevices = mutableListOf<AudioDevice>()
        var currentContexts = mutableListOf<String>()
        var currentDisplays = mutableListOf<Int>()

        var insideZone = false
        var insideVolumeGroup = false

        while (eventType != XmlPullParser.END_DOCUMENT) {
            val tag = parser.name
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    when (tag) {
                        "zone" -> {
                            insideZone = true
                            currentZoneName = parser.getAttributeValue(null, "name")
                            currentIsPrimary = parser.getAttributeValue(null, "isPrimary") == "true"
                            currentOccupantZoneId = parser.getAttributeValue(null, "occupantZoneId")?.toIntOrNull() ?: 0
                            currentVolumeGroups = mutableListOf()
                            currentDisplays = mutableListOf()
                        }
                        "volumeGroups" -> {
                            // no state needed, just container
                        }
                        "group" -> {
                            insideVolumeGroup = true
                            currentDevices = mutableListOf()
                        }
                        "device" -> {
                            currentContexts = mutableListOf()
                            val address = parser.getAttributeValue(null, "address") ?: ""
                            // For now save address here; device contexts will be collected next
                            currentDevices.add(AudioDevice(address, emptyList())) // temp, will update contexts later
                        }
                        "context" -> {
                            val contextAttr = parser.getAttributeValue(null, "context")
                            if (contextAttr != null) currentContexts.add(contextAttr)
                        }
                        "display" -> {
                            val portStr = parser.getAttributeValue(null, "port")
                            portStr?.toIntOrNull()?.let { currentDisplays.add(it) }
                        }
                    }
                }

                XmlPullParser.END_TAG -> {
                    when (tag) {
                        "zone" -> {
                            // When zone ends, push zone with current collected data
                            zones.add(
                                AudioZone(
                                    name = currentZoneName ?: "Unknown",
                                    isPrimary = currentIsPrimary,
                                    occupantZoneId = currentOccupantZoneId,
                                    volumeGroups =currentVolumeGroups.toList() ,
                                    displays = currentDisplays.toList()
                                )
                            )
                            insideZone = false
                        }
                        "group" -> {
                            // Now fill devices in this group with their contexts
                            // The last group devices are in currentDevices, but contexts collected only for last device, so fix that:
                            // To fix this, we have to collect contexts as we read device and context tags correctly
                            // So a better way: Collect devices fully in device start/end tags
                            // We will fix parsing device and contexts below
                            currentVolumeGroups.add(VolumeGroup(currentDevices.toList()))
                            insideVolumeGroup = false
                        }
                        "device" -> {
                            // Update the last device in currentDevices with its contexts
                            val lastIndex = currentDevices.size - 1
                            if (lastIndex >= 0) {
                                val oldDevice = currentDevices[lastIndex]
                                currentDevices[lastIndex] = oldDevice.copy(contexts = currentContexts.toList())
                            }
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        inputStream.close()
        return zones
    }
}
