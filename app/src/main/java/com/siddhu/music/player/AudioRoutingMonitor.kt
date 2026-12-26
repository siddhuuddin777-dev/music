package com.siddhu.music.player

import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Monitors Bluetooth (Classic A2DP & LE Audio), wired, and USB audio outputs via
 * AudioDeviceCallback — zero runtime Bluetooth permission needed.
 *
 * Fires an immediate pause callback on disconnect for earbuds like GOBOULT Z60
 * without waiting solely on delayed ACTION_AUDIO_BECOMING_NOISY broadcasts.
 */
@Singleton
class AudioRoutingMonitor @Inject constructor(
    private val audioManager: AudioManager,
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _connectedOutputName = MutableStateFlow<String?>(null)
    val connectedOutputName: StateFlow<String?> = _connectedOutputName.asStateFlow()

    private val _isBluetoothOutputActive = MutableStateFlow(false)
    val isBluetoothOutputActive: StateFlow<Boolean> = _isBluetoothOutputActive.asStateFlow()

    private var disconnectListener: (() -> Unit)? = null
    private var uiRegistered = false
    private var serviceRegistered = false

    private val callback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) {
            refreshConnectedOutput()
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) {
            val hadExternalRemoved = removedDevices.any { isExternalHeadsetOrBt(it) }
            val stillHasExternal = audioManager
                .getDevices(AudioManager.GET_DEVICES_OUTPUTS)
                .any { isExternalHeadsetOrBt(it) }

            refreshConnectedOutput()

            if (hadExternalRemoved && !stillHasExternal) {
                disconnectListener?.invoke()
            }
        }
    }

    fun startUiObservation() {
        if (uiRegistered) return
        uiRegistered = true
        ensureRegistered()
        refreshConnectedOutput()
    }

    fun stopUiObservation() {
        uiRegistered = false
        unregisterIfUnused()
    }

    fun attachService(onExternalDisconnect: () -> Unit) {
        disconnectListener = onExternalDisconnect
        if (!serviceRegistered) {
            serviceRegistered = true
            ensureRegistered()
        }
        refreshConnectedOutput()
    }

    fun detachService() {
        disconnectListener = null
        serviceRegistered = false
        unregisterIfUnused()
    }

    private fun ensureRegistered() {
        if (uiRegistered || serviceRegistered) {
            try {
                audioManager.unregisterAudioDeviceCallback(callback)
            } catch (_: Exception) {
                // Not previously registered.
            }
            audioManager.registerAudioDeviceCallback(callback, mainHandler)
        }
    }

    private fun unregisterIfUnused() {
        if (!uiRegistered && !serviceRegistered) {
            try {
                audioManager.unregisterAudioDeviceCallback(callback)
            } catch (_: Exception) {
                // Already unregistered.
            }
        }
    }

    private fun refreshConnectedOutput() {
        val outputs = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        val externalDevice = outputs.firstOrNull { isBluetoothOutput(it) }
            ?: outputs.firstOrNull { isWiredOrUsbOutput(it) }

        _isBluetoothOutputActive.value = externalDevice != null && isBluetoothOutput(externalDevice)
        _connectedOutputName.value = externalDevice?.let { device ->
            val rawName = device.productName?.toString()?.trim().orEmpty()
            when {
                rawName.isNotEmpty() -> rawName
                isBluetoothOutput(device) -> "Bluetooth Audio"
                else -> "Headphones"
            }
        }
    }

    private fun isExternalHeadsetOrBt(device: AudioDeviceInfo): Boolean {
        return device.isSink && (isBluetoothOutput(device) || isWiredOrUsbOutput(device))
    }

    private fun isBluetoothOutput(device: AudioDeviceInfo): Boolean {
        if (!device.isSink) return false
        return when (device.type) {
            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
            AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
            -> true
            else -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    device.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                        device.type == AudioDeviceInfo.TYPE_BLE_SPEAKER ||
                        device.type == AudioDeviceInfo.TYPE_BLE_BROADCAST
                } else {
                    false
                }
            }
        }
    }

    private fun isWiredOrUsbOutput(device: AudioDeviceInfo): Boolean {
        if (!device.isSink) return false
        return when (device.type) {
            AudioDeviceInfo.TYPE_WIRED_HEADSET,
            AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
            AudioDeviceInfo.TYPE_USB_HEADSET,
            -> true
            else -> false
        }
    }
}
