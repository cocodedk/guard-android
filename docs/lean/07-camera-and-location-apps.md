# 07 — Which apps may use the camera, and which may see where you are

## Goal

The owner asked for spec 06's microphone page for the camera and for location (GPS) too. Each one
gets its own page, built the same way: Guard lists the launcher apps that are **allowed**, gives each
one a button to its settings, and says what Android shows and where the switch is. Guard does not block
or watch the camera or location. No new permission.

Builds on spec 06. Its honesty rule, the limits and the page layout apply unchanged; only the words
differ.

## Code

- `mic/` becomes `sensor/`. `SensorApps.kt`: `PermittedApp` (was `MicApp`) and `sortedApps` (was
  `micApps`). `SensorAccess.kt`: `enum class Sensor(val permissions: List<String>)` with
  `Microphone` (`RECORD_AUDIO`), `Camera` (`CAMERA`) and `Location` (`ACCESS_FINE_LOCATION`,
  `ACCESS_COARSE_LOCATION`). An app is listed when it holds **any** of the sensor's permissions, so
  an app with only approximate location is listed too. `appsAllowed(context, sensor)` replaces
  `appsWithMicAllowed`; it is a `suspend` function that does its own reading on `Dispatchers.IO`,
  and reads each package's permissions once even when it has several launcher icons. The grant
  check, `holdsAny`, takes plain arrays so a JVM test covers it.
- `ui/MicScreen.kt` becomes `ui/SensorScreen.kt`, taking the `Sensor`. It reads its own list, and
  reads it again on every resume (`LifecycleResumeEffect`), keeping the old list meanwhile. The apps
  sit in one panel. `ui/SensorTexts.kt` maps each sensor to its strings. The shared strings are
  renamed `sensor_loading`, `sensor_count`, `sensor_open`, `sensor_dot_title`, `sensor_privacy`.
  `sensor_partial` holds the "only home-screen apps, full list in Android's settings" sentence,
  shown under the intro on every page, so the `_intro`, `_none` and `_limit` strings no longer repeat it.
- `ui/PageText.kt` holds what About and the sensor pages share: `PageHeader`, `SectionTitle`, `Body`
  and `QuietText`.
- `PromisesSection` shows one button per `Sensor`, in enum order, above `action_about`.
  `MainActivity` keeps `showAbout` and adds `sensor: Sensor?` (null on the home screen).

## Strings (Danish / English)

| Key | Danish | English |
|---|---|---|
| action_camera | Hvilke apps må bruge kameraet? | Which apps may use the camera? |
| camera_title | Kameraet | The camera |
| camera_intro | Disse apps har lov til at bruge kameraet. Det betyder ikke, at de filmer. … (as `mic_intro`) | These apps are allowed to use the camera. That does not mean they are filming. … (as `mic_intro`) |
| camera_none / camera_open_spoken / camera_dot / camera_limit | as the `mic_` strings, with kameraet | as the `mic_` strings, with the camera |
| action_location | Hvilke apps må se, hvor du er? | Which apps may see where you are? |
| location_title | Placering | Location |
| location_intro | Disse apps har lov til at se, hvor telefonen er, præcist eller omtrentligt. Det betyder ikke, at de gør det. … | These apps are allowed to see where the phone is, precisely or roughly. That does not mean they are doing it. … |
| location_dot | Når en app bruger placeringen, viser Android et lille placeringsikon øverst på skærmen. Træk ned fra toppen af skærmen to gange for at finde knappen, der slår placering fra for alle apps. | When an app uses your location, Android shows a small location icon at the top of the screen. Swipe down from the top of the screen twice to find the button that turns location off for all apps. |
| location_limit | … (as `mic_limit`) En app med internet kan stadig gætte groft, hvor du er, ud fra din internetforbindelse. | … (as `mic_limit`) An app with internet access can still roughly guess where you are from your internet connection. |

The exact strings are in `res/values/strings.xml` and `res/values-en/strings.xml`.

## Tests

`sensor/SensorAppsTest` (spec 06's five cases, renamed) and `sensor/HoldsAnyTest` (granted,
not granted, any of several, another permission, missing arrays). `buildSmoke` is the gate.

## Checked by hand on the owner's phone

For each of the three pages, compare the list with Android's own permission list, take the
permission away from one app and come back, and confirm that the app is gone from the list.
