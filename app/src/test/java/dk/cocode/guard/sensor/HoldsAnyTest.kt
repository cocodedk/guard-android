package dk.cocode.guard.sensor

import android.content.pm.PackageInfo
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HoldsAnyTest {
    private val granted = PackageInfo.REQUESTED_PERMISSION_GRANTED
    private val fine = "android.permission.ACCESS_FINE_LOCATION"
    private val coarse = "android.permission.ACCESS_COARSE_LOCATION"
    private val mic = "android.permission.RECORD_AUDIO"

    @Test
    fun grantedPermissionCounts() = assertTrue(holdsAny(arrayOf(mic), intArrayOf(granted), listOf(mic)))

    @Test
    fun requestedButNotGrantedDoesNot() = assertFalse(holdsAny(arrayOf(mic), intArrayOf(0), listOf(mic)))

    @Test
    fun anyOfThePermissionsCounts() =
        assertTrue(holdsAny(arrayOf(mic, coarse), intArrayOf(granted, granted), listOf(fine, coarse)))

    @Test
    fun anotherGrantedPermissionDoesNot() = assertFalse(holdsAny(arrayOf(mic), intArrayOf(granted), listOf(fine)))

    @Test
    fun missingArraysMeanNothingHeld() {
        assertFalse(holdsAny(null, null, listOf(mic)))
        assertFalse(holdsAny(arrayOf(mic), null, listOf(mic)))
    }
}
