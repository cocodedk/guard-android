package dk.cocode.guard.ui

import androidx.annotation.StringRes
import dk.cocode.guard.R
import dk.cocode.guard.sensor.Sensor

/** The words that differ between the sensor pages; the rest (loading, count, buttons) are shared. */
data class SensorTexts(
    @StringRes val action: Int,
    @StringRes val title: Int,
    @StringRes val intro: Int,
    @StringRes val none: Int,
    @StringRes val openSpoken: Int,
    @StringRes val dot: Int,
    @StringRes val limit: Int,
)

fun sensorTexts(sensor: Sensor): SensorTexts = when (sensor) {
    Sensor.Microphone -> SensorTexts(
        R.string.action_mic, R.string.mic_title, R.string.mic_intro, R.string.mic_none,
        R.string.mic_open_spoken, R.string.mic_dot, R.string.mic_limit,
    )
    Sensor.Camera -> SensorTexts(
        R.string.action_camera, R.string.camera_title, R.string.camera_intro, R.string.camera_none,
        R.string.camera_open_spoken, R.string.camera_dot, R.string.camera_limit,
    )
    Sensor.Location -> SensorTexts(
        R.string.action_location, R.string.location_title, R.string.location_intro, R.string.location_none,
        R.string.location_open_spoken, R.string.location_dot, R.string.location_limit,
    )
}
