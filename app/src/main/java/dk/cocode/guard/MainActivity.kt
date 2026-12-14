package dk.cocode.guard

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import dk.cocode.guard.mic.MicApp
import dk.cocode.guard.mic.appsWithMicAllowed
import dk.cocode.guard.notify.alertsAllowed
import dk.cocode.guard.ui.AboutLink
import dk.cocode.guard.ui.AboutScreen
import dk.cocode.guard.ui.aboutUrl
import dk.cocode.guard.ui.versionLine
import dk.cocode.guard.ui.HomeAction
import dk.cocode.guard.ui.HomeCard
import dk.cocode.guard.ui.HomeScreen
import dk.cocode.guard.ui.MicScreen
import dk.cocode.guard.ui.theme.GuardTheme
import dk.cocode.guard.vpn.GuardVpnService
import dk.cocode.guard.vpn.ProtectionRepository
import dk.cocode.guard.vpn.ProtectionStatus
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class Screen { Home, About, Mic }

class MainActivity : ComponentActivity() {
    private val notificationsAllowed = mutableStateOf(true)

    // Null while loading or off the page. Read again on every resume: the owner may come back from
    // settings with the microphone taken away from an app.
    private val micApps = mutableStateOf<List<MicApp>?>(null)
    private val resumes = mutableIntStateOf(0)

    // The answer does not block starting: the VPN consent comes next either way.
    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { requestVpnConsent() }

    private val vpnConsent = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == RESULT_OK) {
            startProtection()
        } else {
            ProtectionRepository.update { state -> state.copy(status = ProtectionStatus.PermissionRefused) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val version = packageManager.getPackageInfo(packageName, 0).let { versionLine(it.versionName.orEmpty(), it.longVersionCode) }
        setContent {
            val state by ProtectionRepository.state.collectAsState()
            var screen by rememberSaveable { mutableStateOf(Screen.Home) }
            BackHandler(enabled = screen != Screen.Home) { screen = Screen.Home }
            LaunchedEffect(screen, resumes.intValue) { micApps.value = if (screen == Screen.Mic) loadMicApps() else null }
            val home = { screen = Screen.Home }
            GuardTheme {
                when (screen) {
                    Screen.About -> AboutScreen(version, ::openLink, home)
                    Screen.Mic -> MicScreen(micApps.value, ::openAppSettings, ::openPrivacySettings, home)
                    Screen.Home -> HomeScreen(
                        state, notificationsAllowed.value, ::onAction, ::onCardAction,
                        onAbout = { screen = Screen.About }, onMic = { screen = Screen.Mic },
                    )
                }
            }
        }
    }

    /** False when no app can open the link. */
    private fun openLink(link: AboutLink): Boolean = try {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(aboutUrl(link, Locale.getDefault().language))))
        true
    } catch (e: ActivityNotFoundException) {
        false
    }

    override fun onResume() {
        super.onResume()
        notificationsAllowed.value = alertsAllowed(this)
        resumes.intValue++
        // Back from settings, lockdown, Private DNS or Always-on may have changed under a running tunnel.
        if (ProtectionRepository.state.value.status == ProtectionStatus.Protected) {
            startService(GuardVpnService.recheckIntent(this))
        }
    }

    private fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.Start, HomeAction.StartAgain, HomeAction.TryAgain -> start()
            HomeAction.Stop -> startService(GuardVpnService.stopIntent(this))
            HomeAction.Starting, HomeAction.None -> Unit
        }
    }

    private fun start() {
        val needsAsk = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (needsAsk) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS) else requestVpnConsent()
    }

    private fun requestVpnConsent() {
        val consent = VpnService.prepare(this)
        if (consent == null) startProtection() else vpnConsent.launch(consent)
    }

    private fun startProtection() {
        startForegroundService(GuardVpnService.startIntent(this))
    }

    private fun onCardAction(card: HomeCard) {
        when (card) {
            HomeCard.StoppedPrivateDns -> openSettings(Intent(Settings.ACTION_WIRELESS_SETTINGS), Intent(Settings.ACTION_SETTINGS))
            HomeCard.NotificationsOff -> openSettings(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName),
            )
            HomeCard.AlwaysOn, HomeCard.StoppedLockdown -> openSettings(Intent(Settings.ACTION_VPN_SETTINGS))
            else -> Unit
        }
    }

    private suspend fun loadMicApps(): List<MicApp> = withContext(Dispatchers.IO) { appsWithMicAllowed(this@MainActivity) }

    private fun openAppSettings(app: MicApp) = openSettings(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", app.packageName, null)),
    )

    private fun openPrivacySettings() = openSettings(Intent(Settings.ACTION_PRIVACY_SETTINGS), Intent(Settings.ACTION_SETTINGS))

    // Opens the first intent some activity handles.
    private fun openSettings(vararg intents: Intent) {
        for (intent in intents) {
            try {
                startActivity(intent)
                return
            } catch (e: ActivityNotFoundException) {
                continue
            }
        }
    }
}
