package dk.cocode.guard.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import dk.cocode.guard.R
import dk.cocode.guard.sensor.PermittedApp
import dk.cocode.guard.sensor.Sensor
import dk.cocode.guard.sensor.appsAllowed
import dk.cocode.guard.ui.fx.NeonScreen
import dk.cocode.guard.ui.fx.neonPanel
import dk.cocode.guard.ui.theme.GuardColors
import kotlinx.coroutines.launch

/**
 * The apps Android allows to use [sensor], each with a way to take that away. Guard only lists and
 * opens settings; it never blocks the sensor.
 */
@Composable
fun SensorScreen(sensor: Sensor, onOpenApp: (PermittedApp) -> Unit, onPrivacy: () -> Unit, onBack: () -> Unit) {
    val texts = sensorTexts(sensor)
    val apps = rememberAppsAllowed(sensor)
    NeonScreen {
        PageHeader(texts.title, onBack)
        Body(texts.intro)
        Body(R.string.sensor_partial)
        texts.note?.let { Body(it) }
        when {
            apps == null -> Body(R.string.sensor_loading)
            apps.isEmpty() -> Body(texts.none)
            else -> AppList(apps, texts.openSpoken, onOpenApp)
        }
        SectionTitle(R.string.sensor_dot_title)
        Body(texts.dot)
        OutlinedAction(R.string.sensor_privacy, onPrivacy)
        QuietText(texts.limit)
    }
}

/**
 * Null until the first read. Read again on every resume, keeping the old list meanwhile: the owner
 * may come back from settings with a permission taken away from an app.
 */
@Composable
private fun rememberAppsAllowed(sensor: Sensor): List<PermittedApp>? {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val apps = remember(sensor) { mutableStateOf<List<PermittedApp>?>(null) }
    LifecycleResumeEffect(sensor) {
        val job = scope.launch { apps.value = appsAllowed(context, sensor) }
        onPauseOrDispose { job.cancel() }
    }
    return apps.value
}

// One panel for the whole list. Each label and its button are two TalkBack stops; the button says
// which app it opens.
@Composable
private fun AppList(apps: List<PermittedApp>, @StringRes openSpoken: Int, onOpenApp: (PermittedApp) -> Unit) {
    Body(stringResource(R.string.sensor_count, apps.size))
    Column(
        modifier = Modifier.fillMaxWidth().neonPanel(GuardColors.Cyan).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        apps.forEach { app ->
            val spoken = stringResource(openSpoken, app.label)
            Body(app.label)
            OutlinedAction(R.string.sensor_open, { onOpenApp(app) }, Modifier.semantics { contentDescription = spoken })
        }
    }
}
