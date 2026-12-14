package dk.cocode.guard.sensor

import org.junit.Assert.assertEquals
import org.junit.Test

class SensorAppsTest {
    private val own = "dk.cocode.guard"

    @Test
    fun sortsByLabelIgnoringCase() {
        val apps = listOf(PermittedApp("zoom", "z"), PermittedApp("Amazon", "a"), PermittedApp("bank", "b"))
        assertEquals(listOf("Amazon", "bank", "zoom"), sortedApps(apps, own).map { it.label })
    }

    @Test
    fun sameLabelIsOrderedByPackage() {
        val apps = listOf(PermittedApp("Notes", "y.notes"), PermittedApp("Notes", "x.notes"))
        assertEquals(listOf("x.notes", "y.notes"), sortedApps(apps, own).map { it.packageName })
    }

    @Test
    fun samePackageTwiceIsListedOnce() {
        val apps = listOf(PermittedApp("Camera", "cam"), PermittedApp("Camera video", "cam"))
        assertEquals(1, sortedApps(apps, own).size)
    }

    @Test
    fun dropsGuardItself() {
        val apps = listOf(PermittedApp("Guard", own), PermittedApp("Recorder", "rec"))
        assertEquals(listOf("rec"), sortedApps(apps, own).map { it.packageName })
    }

    @Test
    fun emptyInEmptyOut() {
        assertEquals(emptyList<PermittedApp>(), sortedApps(emptyList(), own))
    }
}
