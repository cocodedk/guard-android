package dk.cocode.guard.mic

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager

/**
 * The launcher apps (the only ones the manifest's `<queries>` lets Guard see) that hold the
 * microphone permission. "Only while using the app" counts, as Android reports it as granted.
 * Slow on a phone with many apps: call it off the main thread.
 */
fun appsWithMicAllowed(context: Context): List<MicApp> {
    val pm = context.packageManager
    val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val apps = pm.queryIntentActivities(launcher, 0).mapNotNull { info ->
        val pkg = info.activityInfo.packageName
        val packageInfo = try {
            pm.getPackageInfo(pkg, PackageManager.GET_PERMISSIONS)
        } catch (e: PackageManager.NameNotFoundException) {
            return@mapNotNull null // uninstalled while we looked
        }
        if (micGranted(packageInfo)) MicApp(info.loadLabel(pm).toString(), pkg) else null
    }
    return micApps(apps, context.packageName)
}

private fun micGranted(info: PackageInfo): Boolean {
    val index = info.requestedPermissions?.indexOf(Manifest.permission.RECORD_AUDIO) ?: -1
    if (index < 0) return false
    val flags = info.requestedPermissionsFlags?.getOrNull(index) ?: return false
    return flags and PackageInfo.REQUESTED_PERMISSION_GRANTED != 0
}
