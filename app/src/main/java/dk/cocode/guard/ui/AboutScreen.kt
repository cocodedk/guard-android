package dk.cocode.guard.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import dk.cocode.guard.R
import dk.cocode.guard.ui.fx.NeonScreen

private val links = listOf(
    AboutLink.Website to R.string.link_website,
    AboutLink.Privacy to R.string.link_privacy,
    AboutLink.Source to R.string.link_source,
    AboutLink.Issues to R.string.link_issues,
)

private val credits = listOf(
    R.string.credit_adguard,
    R.string.credit_spamhaus,
    R.string.credit_feodo,
    R.string.credit_androidx,
)

/**
 * The About page. [openLink] returns false when no app can open the link, and the page then says so
 * under the links instead of failing silently.
 */
@Composable
fun AboutScreen(version: String, openLink: (AboutLink) -> Boolean, onBack: () -> Unit) {
    var noBrowser by rememberSaveable { mutableStateOf(false) }
    val open = { link: AboutLink -> noBrowser = !openLink(link) }
    NeonScreen {
        PageHeader(R.string.about_title, onBack)
        Body(stringResource(R.string.about_version, version))
        Body(R.string.about_what)
        SectionTitle(R.string.about_vpn_title)
        Body(R.string.about_vpn_body)
        SectionTitle(R.string.about_free_title)
        Body(R.string.about_free_body)
        SectionTitle(R.string.about_links_title)
        links.forEach { (link, label) -> OutlinedAction(label, { open(link) }) }
        if (noBrowser) Body(R.string.link_no_browser)
        SectionTitle(R.string.about_credits_title)
        credits.forEach { QuietText(it) }
        SectionTitle(R.string.about_made_by_title)
        Body(R.string.about_made_by)
        OutlinedAction(R.string.link_contact, { open(AboutLink.Contact) })
    }
}
