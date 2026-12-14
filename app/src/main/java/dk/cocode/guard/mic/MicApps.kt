package dk.cocode.guard.mic

import java.text.Collator

/** An app that Android allows to use the microphone. Allowed is not the same as listening. */
data class MicApp(val label: String, val packageName: String)

/** Sorts by label (locale-aware, case-insensitive), then by package; lists each package once and drops Guard itself. */
fun micApps(apps: List<MicApp>, ownPackage: String): List<MicApp> {
    val collator = Collator.getInstance().apply { strength = Collator.SECONDARY }
    return apps.distinctBy { it.packageName }
        .filter { it.packageName != ownPackage }
        .sortedWith(compareBy(collator) { app: MicApp -> app.label }.thenBy { it.packageName })
}
