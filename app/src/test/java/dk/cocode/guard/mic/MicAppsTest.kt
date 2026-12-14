package dk.cocode.guard.mic

import org.junit.Assert.assertEquals
import org.junit.Test

class MicAppsTest {
    private val own = "dk.cocode.guard"

    @Test
    fun sortsByLabelIgnoringCase() {
        val apps = listOf(MicApp("zoom", "z"), MicApp("Amazon", "a"), MicApp("bank", "b"))
        assertEquals(listOf("Amazon", "bank", "zoom"), micApps(apps, own).map { it.label })
    }

    @Test
    fun sameLabelIsOrderedByPackage() {
        val apps = listOf(MicApp("Notes", "y.notes"), MicApp("Notes", "x.notes"))
        assertEquals(listOf("x.notes", "y.notes"), micApps(apps, own).map { it.packageName })
    }

    @Test
    fun samePackageTwiceIsListedOnce() {
        val apps = listOf(MicApp("Camera", "cam"), MicApp("Camera video", "cam"))
        assertEquals(1, micApps(apps, own).size)
    }

    @Test
    fun dropsGuardItself() {
        val apps = listOf(MicApp("Guard", own), MicApp("Recorder", "rec"))
        assertEquals(listOf("rec"), micApps(apps, own).map { it.packageName })
    }

    @Test
    fun emptyInEmptyOut() {
        assertEquals(emptyList<MicApp>(), micApps(emptyList(), own))
    }
}
