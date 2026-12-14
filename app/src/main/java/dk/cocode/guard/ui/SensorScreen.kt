package dk.cocode.guard.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dk.cocode.guard.R
import dk.cocode.guard.sensor.PermittedApp
import dk.cocode.guard.sensor.Sensor
import dk.cocode.guard.ui.fx.CondensedText
import dk.cocode.guard.ui.fx.NeonScreen
import dk.cocode.guard.ui.fx.neonPanel
import dk.cocode.guard.ui.theme.GuardColors

/**
 * The apps Android allows to use [sensor], each with a way to take that away. [apps] is null while
 * the list is being read. Guard only lists and opens settings; it never blocks the sensor.
 */
@Composable
fun SensorScreen(
    sensor: Sensor,
    apps: List<PermittedApp>?,
    onOpenApp: (PermittedApp) -> Unit,
    onPrivacy: () -> Unit,
    onBack: () -> Unit,
) {
    val texts = sensorTexts(sensor)
    NeonScreen {
        OutlinedAction(R.string.action_back, onBack)
        CondensedText(
            text = stringResource(texts.title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        Body(stringResource(texts.intro))
        when {
            apps == null -> Body(stringResource(R.string.sensor_loading))
            apps.isEmpty() -> Body(stringResource(texts.none))
            else -> {
                Body(stringResource(R.string.sensor_count, apps.size))
                apps.forEach { AppRow(it, texts.openSpoken) { onOpenApp(it) } }
            }
        }
        CondensedText(
            text = stringResource(R.string.sensor_dot_title),
            style = MaterialTheme.typography.titleMedium,
            color = GuardColors.Cyan,
            spacing = 3.sp,
            modifier = Modifier.padding(top = 24.dp).semantics { heading() },
        )
        Body(stringResource(texts.dot))
        OutlinedAction(R.string.sensor_privacy, onPrivacy)
        Text(
            text = stringResource(texts.limit),
            style = MaterialTheme.typography.bodyMedium,
            color = GuardColors.OnNightQuiet,
        )
    }
}

@Composable
private fun Body(text: String) = Text(text, style = MaterialTheme.typography.bodyLarge)

// The label and the button are two TalkBack stops; the button says which app it opens.
@Composable
private fun AppRow(app: PermittedApp, @StringRes openSpoken: Int, onOpen: () -> Unit) {
    val spoken = stringResource(openSpoken, app.label)
    Column(
        modifier = Modifier.fillMaxWidth().neonPanel(GuardColors.Cyan).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Body(app.label)
        OutlinedAction(R.string.sensor_open, onOpen, Modifier.semantics { contentDescription = spoken })
    }
}
