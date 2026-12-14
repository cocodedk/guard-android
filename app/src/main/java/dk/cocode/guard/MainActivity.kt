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
import dk.cocode.guard.sensor.PermittedApp
import dk.cocode.guard.sensor.Sensor
import dk.cocode.guard.sensor.appsAllowed
import dk.cocode.guard.notify.alertsAllowed
import dk.cocode.guard.ui.AboutLink
import dk.cocode.guard.ui.AboutScreen
import dk.cocode.guard.ui.aboutUrl
import dk.cocode.guard.ui.versionLine
import dk.cocode.guard.ui.HomeAction
import dk.cocode.guard.ui.HomeCard
import dk.cocode.guard.ui.HomeScreen
import dk.cocode.guard.ui.SensorScreen
import dk.cocode.guard.ui.theme.GuardTheme
import dk.cocode.guard.vpn.GuardVpnService
import dk.cocode.guard.vpn.ProtectionRepository
import dk.cocode.guard.vpn.ProtectionStatus
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class Screen(val sensor: Sensor? = null) {
    Home, About, Microphone(Sensor.Microphone), Camera(Sensor.Camera), Location(Sensor.Location),
}

class MainActivity : ComponentActivity() {
    private val notificationsAllowed = mutableStateOf(true)

    // Null while loading or off the page. Read again on every resume: the owner may come back from
    // settings with a permission taken away from an app.
    private val sensorApps = mutableStateOf<List<PermittedApp>?>(null)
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
            LaunchedEffect(screen, resumes.intValue) { sensorApps.value = screen.sensor?.let { loadApps(it) } }
            val home = { screen = Screen.Home }
            GuardTheme {
                val sensor = screen.sensor
                when {
                    sensor != null -> SensorScreen(sensor, sensorApps.value, ::openAppSettings, ::openPrivacySettings, home)
                    screen == Screen.About -> AboutScreen(version, ::openLink, home)
                    else -> HomeScreen(
                        state, notificationsAllowed.value, ::onAction, ::onCardAction,
                        onAbout = { screen = Screen.About },
                        onSensor = { s -> screen = Screen.entries.first { it.sensor == s } },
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

    private suspend fun loadApps(sensor: Sensor): List<PermittedApp> =
        withContext(Dispatchers.IO) { appsAllowed(this@MainActivity, sensor) }

    private fun openAppSettings(app: PermittedApp) = openSettings(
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
