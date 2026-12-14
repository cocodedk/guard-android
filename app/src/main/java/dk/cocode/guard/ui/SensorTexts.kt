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
    @StringRes val note: Int? = null, // the in-use notice (spec 08), for the sensors Android reports
)

fun sensorTexts(sensor: Sensor): SensorTexts = when (sensor) {
    Sensor.Microphone -> SensorTexts(
        action = R.string.action_mic, title = R.string.mic_title, intro = R.string.mic_intro,
        none = R.string.mic_none, openSpoken = R.string.mic_open_spoken, dot = R.string.mic_dot,
        limit = R.string.mic_limit, note = R.string.inuse_note,
    )
    Sensor.Camera -> SensorTexts(
        action = R.string.action_camera, title = R.string.camera_title, intro = R.string.camera_intro,
        none = R.string.camera_none, openSpoken = R.string.camera_open_spoken, dot = R.string.camera_dot,
        limit = R.string.camera_limit, note = R.string.inuse_note,
    )
    Sensor.Location -> SensorTexts(
        action = R.string.action_location, title = R.string.location_title, intro = R.string.location_intro,
        none = R.string.location_none, openSpoken = R.string.location_open_spoken, dot = R.string.location_dot,
        limit = R.string.location_limit,
    )
}
