package dk.cocode.guard.vpn

import android.content.Context
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.media.AudioRecordingConfiguration
import android.os.Handler
import android.os.Looper
import dk.cocode.guard.notify.cancelInUse
import dk.cocode.guard.notify.postInUse
import dk.cocode.guard.sensor.Change
import dk.cocode.guard.sensor.InUse
import dk.cocode.guard.sensor.InUseWatch

/**
 * While protection runs, posts a quiet notice when some app uses the microphone or camera. Android
 * hides which app from Guard, so the notice never names one. Callbacks arrive on the main thread.
 */
class InUseMonitor(private val context: Context) {
    private val handler = Handler(Looper.getMainLooper())
    private val audio = context.getSystemService(AudioManager::class.java)
    private val cameras = context.getSystemService(CameraManager::class.java)
    private var watch: InUseWatch? = null

    private val audioCallback = object : AudioManager.AudioRecordingCallback() {
        override fun onRecordingConfigChanged(configs: List<AudioRecordingConfiguration>) =
            report(watch?.microphone(configs.size))
    }

    private val cameraCallback = object : CameraManager.AvailabilityCallback() {
        override fun onCameraUnavailable(cameraId: String) = report(watch?.cameraOpened(cameraId))
        override fun onCameraAvailable(cameraId: String) = report(watch?.cameraClosed(cameraId))
    }

    fun start() {
        if (watch != null) return
        watch = InUseWatch()
        InUse.entries.forEach { cancelInUse(context, it) } // a notice left by a killed process
        audio.registerAudioRecordingCallback(audioCallback, handler)
        cameras.registerAvailabilityCallback(cameraCallback, handler)
        report(watch?.microphone(audio.activeRecordingConfigurations.size)) // a recording already running
    }

    fun stop() {
        if (watch == null) return
        watch = null
        audio.unregisterAudioRecordingCallback(audioCallback)
        cameras.unregisterAvailabilityCallback(cameraCallback)
        InUse.entries.forEach { cancelInUse(context, it) }
    }

    private fun report(change: Change?) {
        if (change == null) return
        if (change.inUse) postInUse(context, change.what) else cancelInUse(context, change.what)
    }
}
