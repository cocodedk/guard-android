package dk.cocode.guard.ui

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
import dk.cocode.guard.mic.MicApp
import dk.cocode.guard.ui.fx.CondensedText
import dk.cocode.guard.ui.fx.NeonScreen
import dk.cocode.guard.ui.fx.neonPanel
import dk.cocode.guard.ui.theme.GuardColors

/**
 * The apps Android allows to use the microphone, each with a way to take that away. [apps] is null
 * while the list is being read. Guard only lists and opens settings; it never blocks the microphone.
 */
@Composable
fun MicScreen(apps: List<MicApp>?, onOpenApp: (MicApp) -> Unit, onPrivacy: () -> Unit, onBack: () -> Unit) {
    NeonScreen {
        OutlinedAction(R.string.action_back, onBack)
        CondensedText(
            text = stringResource(R.string.mic_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        Body(stringResource(R.string.mic_intro))
        when {
            apps == null -> Body(stringResource(R.string.mic_loading))
            apps.isEmpty() -> Body(stringResource(R.string.mic_none))
            else -> {
                Body(stringResource(R.string.mic_count, apps.size))
                apps.forEach { MicAppRow(it) { onOpenApp(it) } }
            }
        }
        CondensedText(
            text = stringResource(R.string.mic_dot_title),
            style = MaterialTheme.typography.titleMedium,
            color = GuardColors.Cyan,
            spacing = 3.sp,
            modifier = Modifier.padding(top = 24.dp).semantics { heading() },
        )
        Body(stringResource(R.string.mic_dot))
        OutlinedAction(R.string.mic_privacy, onPrivacy)
        Text(
            text = stringResource(R.string.mic_limit),
            style = MaterialTheme.typography.bodyMedium,
            color = GuardColors.OnNightQuiet,
        )
    }
}

@Composable
private fun Body(text: String) = Text(text, style = MaterialTheme.typography.bodyLarge)

// The label and the button are two TalkBack stops; the button says which app it opens.
@Composable
private fun MicAppRow(app: MicApp, onOpen: () -> Unit) {
    val spoken = stringResource(R.string.mic_open_spoken, app.label)
    Column(
        modifier = Modifier.fillMaxWidth().neonPanel(GuardColors.Cyan).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Body(app.label)
        OutlinedAction(R.string.mic_open, onOpen, Modifier.semantics { contentDescription = spoken })
    }
}
