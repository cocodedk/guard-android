package dk.cocode.guard.sensor

import java.text.Collator

/** An app that Android allows to use a sensor. Allowed is not the same as using it. */
data class PermittedApp(val label: String, val packageName: String)

/** Sorts by label (locale-aware, case-insensitive), then by package; lists each package once and drops Guard itself. */
fun sortedApps(apps: List<PermittedApp>, ownPackage: String): List<PermittedApp> {
    val collator = Collator.getInstance().apply { strength = Collator.SECONDARY }
    return apps.distinctBy { it.packageName }
        .filter { it.packageName != ownPackage }
        .sortedWith(compareBy(collator) { app: PermittedApp -> app.label }.thenBy { it.packageName })
}
