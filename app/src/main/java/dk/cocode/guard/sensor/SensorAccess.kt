package dk.cocode.guard.sensor

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager

/** The sensors whose permitted apps Guard lists; an app is listed when it holds any of the permissions. */
enum class Sensor(val permissions: List<String>) {
    Microphone(listOf(Manifest.permission.RECORD_AUDIO)),
    Camera(listOf(Manifest.permission.CAMERA)),
    Location(listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)),
}

/**
 * The launcher apps (the only ones the manifest's `<queries>` lets Guard see) that hold one of
 * [sensor]'s permissions. "Only while using the app" counts, as Android reports it as granted.
 * Slow on a phone with many apps: call it off the main thread.
 */
fun appsAllowed(context: Context, sensor: Sensor): List<PermittedApp> {
    val pm = context.packageManager
    val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val apps = pm.queryIntentActivities(launcher, 0).mapNotNull { info ->
        val pkg = info.activityInfo.packageName
        val packageInfo = try {
            pm.getPackageInfo(pkg, PackageManager.GET_PERMISSIONS)
        } catch (e: PackageManager.NameNotFoundException) {
            return@mapNotNull null // uninstalled while we looked
        }
        if (sensor.permissions.any { granted(packageInfo, it) }) PermittedApp(info.loadLabel(pm).toString(), pkg) else null
    }
    return sortedApps(apps, context.packageName)
}

private fun granted(info: PackageInfo, permission: String): Boolean {
    val index = info.requestedPermissions?.indexOf(permission) ?: -1
    if (index < 0) return false
    val flags = info.requestedPermissionsFlags?.getOrNull(index) ?: return false
    return flags and PackageInfo.REQUESTED_PERMISSION_GRANTED != 0
}
