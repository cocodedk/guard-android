package dk.cocode.guard.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dk.cocode.guard.R
import dk.cocode.guard.ui.fx.CondensedText
import dk.cocode.guard.ui.theme.GuardColors

// Text building blocks the home screen sections and the pages below it share.

/** The back button, then the page title as a heading. */
@Composable
fun PageHeader(@StringRes title: Int, onBack: () -> Unit) {
    OutlinedAction(R.string.action_back, onBack)
    CondensedText(
        text = stringResource(title),
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier.semantics { heading() },
    )
}

/** A section heading; on a page it keeps 24dp above it, inside a panel pass a plain [Modifier]. */
@Composable
fun SectionTitle(@StringRes title: Int, modifier: Modifier = Modifier.padding(top = 24.dp)) = CondensedText(
    text = stringResource(title),
    style = MaterialTheme.typography.titleMedium,
    color = GuardColors.Cyan,
    spacing = 3.sp,
    modifier = modifier.semantics { heading() },
)

@Composable
fun Body(text: String) = Text(text, style = MaterialTheme.typography.bodyLarge)

@Composable
fun Body(@StringRes text: Int) = Body(stringResource(text))

/** Small print in the quiet text color. */
@Composable
fun QuietText(@StringRes text: Int) = Text(
    text = stringResource(text),
    style = MaterialTheme.typography.bodyMedium,
    color = GuardColors.OnNightQuiet,
)
