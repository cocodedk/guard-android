# 08 — A notice when the microphone or camera is in use

## Goal

The owner asked to be told when an app uses the microphone. While protection is on, Guard posts a
quiet notification when **some** app starts using the microphone or the camera, and removes it when
the use ends. Android does not tell ordinary apps **which** app it is; the notification says so and
points to the green dot, which does. No new permission.

Builds on specs 01, 06 and 07. Read `CLAUDE.md` first; its rules apply.

## Honesty rule

- Never name an app, and never guess one. Say "en app", and point to the green dot.
- Never say Guard stopped, blocked or recorded anything.
- Say that it works only while protection is on (the service is what keeps Guard running).

## What Android tells Guard (no permission needed)

- **Microphone:** `AudioManager.registerAudioRecordingCallback`. `onRecordingConfigChanged(configs)`
  gives the active recordings on the phone. For an app like Guard, the recording app's identity is
  hidden; only the number of active recordings is used.
- **Camera:** `CameraManager.registerAvailabilityCallback`. `onCameraUnavailable(id)` means some app
  opened that camera; `onCameraAvailable(id)` means it was closed.
- Both are registered in `GuardVpnService` when protection starts and unregistered at every stop,
  on the service's main-thread handler.

## Logic (Android-free, `sensor/InUse.kt`)

```kotlin
enum class InUse { Microphone, Camera }

class InUseWatch {
    fun microphone(activeRecordings: Int): Change?   // Started / Ended / null when no change
    fun cameraOpened(id: String): Change?
    fun cameraClosed(id: String): Change?
}
data class Change(val what: InUse, val inUse: Boolean)
```

- The microphone is in use while `activeRecordings > 0`; the camera while at least one camera id is
  open. A change is reported only when that yes/no flips, so several recordings or cameras give one
  notification.
- The camera's first `onCameraAvailable` calls after registering report the current state. They are
  not changes, because the camera starts out "not in use".

## The notification

- A new channel `inuse` ("Mikrofon og kamera" / "Microphone and camera"), importance **low**: a small
  icon in the status bar and an entry in the notification shade, but no sound and no pop-up, so it
  never interrupts a call or a video.
- The small icon is a microphone (`ic_inuse_mic`) or a camera (`ic_inuse_camera`): white vector
  drawables, 24dp, as Android requires for a status-bar icon. Its meaning is also in the title's words.
- One notification per sensor, with fixed ids. It is posted when that sensor's use starts and
  cancelled when the use ends or protection stops. Tapping it opens Guard.
- The owner can turn the channel off in Android's notification settings like any other.

| Key | Danish | English |
|---|---|---|
| inuse_channel | Mikrofon og kamera | Microphone and camera |
| inuse_mic_title | En app bruger mikrofonen | An app is using the microphone |
| inuse_camera_title | En app bruger kameraet | An app is using the camera |
| inuse_text | Android viser ikke Guard hvilken app. På Android 12 og nyere kan du trække ned fra toppen og trykke på den grønne prik for at se den. | Android doesn't tell Guard which app. On Android 12 and later, swipe down from the top and tap the green dot to see it. |
| inuse_note | Mens beskyttelsen er slået til, giver Guard besked med et lille ikon øverst på skærmen, når en app bruger mikrofonen eller kameraet. | While protection is on, Guard shows a small icon at the top of the screen when an app uses the microphone or camera. |

`inuse_note` is shown on the microphone and camera pages, under the intro (`SensorTexts.note`).

## Permissions

None added. `POST_NOTIFICATIONS` is already asked for at start (spec 01).

## Limits (stated, not solved)

- Only while protection is on.
- The green dot exists on Android 12 and later only; the notice says so.
- `mic_limit` and `camera_limit` say Guard cannot see **which** app, since it now sees **that** one is used.
- `start()` first cancels any notice a killed process left behind.
- No app name.
- Phone calls, the voice assistant, video calls and face unlock also use the microphone or camera and
  will show the notice too.

## Files

- `sensor/InUse.kt` (new, Android-free), `vpn/InUseMonitor.kt` (new: registers both callbacks,
  feeds `InUseWatch`, posts and cancels), `notify/` (the channel), `vpn/GuardVpnService.kt` (start and
  stop the monitor; keep it under 200 lines), `ui/SensorScreen.kt` (`inuse_note` for microphone and
  camera), both `strings.xml`.

## Acceptance tests (JVM, offline)

- `sensor/InUseWatchTest`: `micStartsOnceForTwoRecordings`; `micEndsWhenNoneLeft`;
  `cameraStartsOnFirstOpenAndEndsOnLastClose`; `initialCameraAvailableIsNoChange`;
  `noChangeIsNull`.
- `buildSmoke` is the gate.

## Checked by hand on the owner's phone

With protection on: open the voice recorder, and the microphone notice appears silently, then goes
away when recording stops; the same for the camera app; stop protection, and nothing more appears;
with TalkBack, the notice reads as its title and text.

## Out of scope

Naming the app, alerts while protection is off, location (Android gives no such signal), a history
of uses, a sound or a pop-up.
