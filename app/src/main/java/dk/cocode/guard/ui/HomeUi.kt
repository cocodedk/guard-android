package dk.cocode.guard.ui

import dk.cocode.guard.R
import dk.cocode.guard.iplist.ListState
import dk.cocode.guard.iplist.ListStatus
import dk.cocode.guard.vpn.ProtectionState
import dk.cocode.guard.vpn.ProtectionStatus
import dk.cocode.guard.vpn.StopReason

enum class Tone { Ok, Notice, Urgent }

enum class HomeCard {
    PermissionRefused, StoppedRevoked, StoppedLockdown, StoppedPrivateDns, StoppedError, AlwaysOn, NotificationsOff, AutoStart,
}

enum class HomeAction { Start, Starting, Stop, StartAgain, TryAgain, None }

data class HomeUi(
    val statusText: Int,
    val statusTone: Tone,
    val detailText: Int?,
    val cards: List<HomeCard>,
    val primaryAction: HomeAction,
    val showCounter: Boolean,
    val addressLists: List<ListStatus> = emptyList(), // only in Protected
    val addressBlockingOff: Boolean = false, // Protected with no list Active
    val showRecent: Boolean = false, // only in Protected; the rows come from state.recentBlocks
)

/** What the screen shows for a state: the whole journey in one pure function. */
fun homeUi(state: ProtectionState, notificationsAllowed: Boolean): HomeUi {
    val notificationsCard = listOfNotNull(HomeCard.NotificationsOff.takeUnless { notificationsAllowed })
    return when (val status = state.status) {
        ProtectionStatus.Off -> HomeUi(
            R.string.status_off, Tone.Notice, R.string.detail_off, notificationsCard, HomeAction.Start, false,
        )
        ProtectionStatus.PermissionRefused -> HomeUi(
            R.string.status_off, Tone.Notice, null, listOf(HomeCard.PermissionRefused), HomeAction.TryAgain, false,
        )
        ProtectionStatus.Starting -> HomeUi(
            R.string.status_starting, Tone.Notice, null, emptyList(), HomeAction.Starting, false,
        )
        ProtectionStatus.Protected -> HomeUi(
            statusText = R.string.status_protected,
            statusTone = Tone.Ok,
            detailText = R.string.detail_protected,
            // Once Always-on is set, its card replaces the offer to start automatically.
            cards = if (state.alwaysOn) listOf(HomeCard.AlwaysOn) + notificationsCard else notificationsCard + HomeCard.AutoStart,
            primaryAction = if (state.alwaysOn) HomeAction.None else HomeAction.Stop,
            showCounter = true,
            addressLists = state.addressLists,
            addressBlockingOff = state.addressLists.none { it.state == ListState.Active },
            showRecent = true,
        )
        is ProtectionStatus.Stopped -> HomeUi(
            R.string.status_off, Tone.Urgent, null, listOf(stoppedCard(status.reason)), HomeAction.StartAgain, false,
        )
    }
}

private fun stoppedCard(reason: StopReason) = when (reason) {
    StopReason.Revoked -> HomeCard.StoppedRevoked
    StopReason.Lockdown -> HomeCard.StoppedLockdown
    StopReason.PrivateDns -> HomeCard.StoppedPrivateDns
    StopReason.Error -> HomeCard.StoppedError
}
