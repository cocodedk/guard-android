package dk.cocode.guard.sensor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InUseWatchTest {
    private val watch = InUseWatch()

    @Test
    fun micStartsOnceForTwoRecordings() {
        assertEquals(Change(InUse.Microphone, true), watch.microphone(1))
        assertNull(watch.microphone(2))
    }

    @Test
    fun micEndsWhenNoneLeft() {
        watch.microphone(2)
        assertNull(watch.microphone(1))
        assertEquals(Change(InUse.Microphone, false), watch.microphone(0))
    }

    @Test
    fun cameraStartsOnFirstOpenAndEndsOnLastClose() {
        assertEquals(Change(InUse.Camera, true), watch.cameraOpened("0"))
        assertNull(watch.cameraOpened("1"))
        assertNull(watch.cameraClosed("0"))
        assertEquals(Change(InUse.Camera, false), watch.cameraClosed("1"))
    }

    @Test
    fun initialCameraAvailableIsNoChange() = assertNull(watch.cameraClosed("0"))

    @Test
    fun noChangeIsNull() = assertNull(watch.microphone(0))
}
