package dk.cocode.guard.sensor

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** The sensors whose permitted apps Guard lists; an app is listed when it holds any of the permissions. */
enum class Sensor(val permissions: List<String>) {
    Microphone(listOf(Manifest.permission.RECORD_AUDIO)),
    Camera(listOf(Manifest.permission.CAMERA)),
    Location(listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)),
}

/**
 * The launcher apps (the only ones the manifest's `<queries>` lets Guard see) that hold one of
 * [sensor]'s permissions. "Only while using the app" counts, as Android reports it as granted.
 */
suspend fun appsAllowed(context: Context, sensor: Sensor): List<PermittedApp> = withContext(Dispatchers.IO) {
    val pm = context.packageManager
    val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val apps = pm.queryIntentActivities(launcher, 0)
        .distinctBy { it.activityInfo.packageName } // one permission read per app, not per launcher icon
        .filter { ensureActive(); holds(pm, it.activityInfo.packageName, sensor) } // stops when the page pauses
        .map { PermittedApp(it.loadLabel(pm).toString(), it.activityInfo.packageName) }
    sortedApps(apps, context.packageName)
}

private fun holds(pm: PackageManager, pkg: String, sensor: Sensor): Boolean = try {
    val info = pm.getPackageInfo(pkg, PackageManager.GET_PERMISSIONS)
    holdsAny(info.requestedPermissions, info.requestedPermissionsFlags, sensor.permissions)
} catch (e: PackageManager.NameNotFoundException) {
    false // uninstalled while we looked
}

/** True when any of [permissions] is among [requested] with its [flags] entry marked granted. */
internal fun holdsAny(requested: Array<String>?, flags: IntArray?, permissions: List<String>): Boolean {
    if (requested == null || flags == null) return false
    return requested.zip(flags.toList()).any { (permission, flag) ->
        permission in permissions && flag and PackageInfo.REQUESTED_PERMISSION_GRANTED != 0
    }
}
