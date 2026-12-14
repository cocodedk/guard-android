package dk.cocode.guard.sensor

/** The sensors Android tells any app about while they are in use (not location). */
enum class InUse { Microphone, Camera }

data class Change(val what: InUse, val inUse: Boolean)

/**
 * Turns Android's callbacks into "started" and "ended", once each however many recordings or
 * cameras are open at a time. Every method returns null when the yes/no did not flip.
 */
class InUseWatch {
    private var recording = false
    private val openCameras = mutableSetOf<String>()

    fun microphone(activeRecordings: Int): Change? {
        val now = activeRecordings > 0
        if (now == recording) return null
        recording = now
        return Change(InUse.Microphone, now)
    }

    fun cameraOpened(id: String): Change? =
        if (openCameras.add(id) && openCameras.size == 1) Change(InUse.Camera, true) else null

    // Android reports every closed camera once right after registering; those were never opened here.
    fun cameraClosed(id: String): Change? =
        if (openCameras.remove(id) && openCameras.isEmpty()) Change(InUse.Camera, false) else null
}
