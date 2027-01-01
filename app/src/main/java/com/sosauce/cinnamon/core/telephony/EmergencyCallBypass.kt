package com.sosauce.cinnamon.core.telephony

import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager
import android.telephony.PhoneNumberUtils
import com.sosauce.cinnamon.core.datastore.PreferencesKeys
import com.sosauce.cinnamon.core.datastore.dataStore
import kotlinx.coroutines.flow.first

class EmergencyCallBypass(private val context: Context) {
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val notificationManager = context.getSystemService(NotificationManager::class.java)

    private var originalMode: Int? = null
    private var originalRingVolume: Int? = null
    private var originalInterruptionFilter: Int? = null

    suspend fun ringForIncoming(number: String?) {
        if (number.isNullOrBlank()) return
        val preferences = context.dataStore.data.first()
        if (preferences[PreferencesKeys.EMERGENCY_RING_ENABLED] != true) return
        if (!notificationManager.isNotificationPolicyAccessGranted) return

        val selectedNumbers = preferences[PreferencesKeys.EMERGENCY_RING_CONTACTS].orEmpty()
        val incoming = normalize(number)
        val selected = selectedNumbers.any { normalize(it) == incoming }
        if (!selected) return

        if (originalMode == null) {
            originalMode = audioManager.ringerMode
            originalRingVolume = audioManager.getStreamVolume(AudioManager.STREAM_RING)
            originalInterruptionFilter = notificationManager.currentInterruptionFilter
        }

        notificationManager.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL)
        audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
        audioManager.setStreamVolume(
            AudioManager.STREAM_RING,
            audioManager.getStreamMaxVolume(AudioManager.STREAM_RING),
            0
        )
    }

    fun restore() {
        originalMode?.let { audioManager.ringerMode = it }
        originalRingVolume?.let { volume ->
            audioManager.setStreamVolume(AudioManager.STREAM_RING, volume, 0)
        }
        originalInterruptionFilter?.let { notificationManager.setInterruptionFilter(it) }
        originalMode = null
        originalRingVolume = null
        originalInterruptionFilter = null
    }

    private fun normalize(number: String): String =
        PhoneNumberUtils.normalizeNumber(number).ifBlank { number.filter(Char::isDigit) }
}
