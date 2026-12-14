# 06 — Which apps may use the microphone

## Goal

The owner worries that the phone listens to them in secret. Guard cannot stop or watch the
microphone for other apps: Android keeps that to itself, and only root or a system app could. What
Guard can do, with no new permission, is list every app that is **allowed** to use the microphone
and take the owner, with one tap, to the page where that permission is removed. The page also says
plainly what Android itself already shows (the green dot) and where the microphone switch is.

Builds on specs 01–05 as merged. Read `CLAUDE.md` first; its rules apply, including accessibility
and the 200-line limit.

## Honesty rule

Every line on the page must be true of the app as merged:

- Never say Guard blocks, stops, guards or watches the microphone. It **lists** apps and **opens**
  Android's settings.
- Never say an app on the list is listening. Being allowed is not using.
- Say that apps without an icon on the home screen are not on the list (see Limits), so the owner
  never reads the list as complete.

## What is listed (`mic/`)

Android-free, `mic/MicApps.kt`:

```kotlin
data class MicApp(val label: String, val packageName: String)

/** Sorts by label (locale-aware, case-insensitive), then by package; drops Guard itself. */
fun micApps(apps: List<MicApp>, ownPackage: String): List<MicApp>
```

Android side, `mic/MicAccess.kt`:

```kotlin
fun appsWithMicAllowed(context: Context): List<MicApp>
```

- Walks the packages the manifest's existing `<queries>` makes visible (apps with a launcher icon):
  `queryIntentActivities(MAIN + LAUNCHER)`, distinct by package.
- For each, `getPackageInfo(pkg, GET_PERMISSIONS)`: the app is listed when `RECORD_AUDIO` is in
  `requestedPermissions` and its `requestedPermissionsFlags` entry has `REQUESTED_PERMISSION_GRANTED`.
  "Only while using the app" counts as allowed (Android reports it as granted).
- `label` is the app's launcher label; it never falls back to a guess.
- Read on the main thread is too slow on a phone with many apps: run it on `Dispatchers.IO` when the
  page opens and again in `onResume` (the owner may come back from settings with a permission
  removed). Nothing is stored, logged or sent.

## The page (`ui/MicScreen.kt`)

A third screen. `MainActivity`'s `showAbout` becomes
`var screen by rememberSaveable { mutableStateOf(Screen.Home) }` with `enum class Screen { Home,
About, Mic }`; `BackHandler` returns to Home from the other two. Scrolls, `safeDrawingPadding`, no
fixed heights, same neon look as the About page.

Top to bottom:

1. Back button (`mic_back`), then the heading `mic_title` (`heading()`).
2. `mic_intro`.
3. While loading: `mic_loading`. When none: `mic_none`. Otherwise the count `mic_count`, then one
   row per app: the label as text, and an outlined button `mic_open` (≥ 48dp) whose spoken label is
   `mic_open_spoken` with the app's label, opening
   `Settings.ACTION_APPLICATION_DETAILS_SETTINGS` for `package:<packageName>`. Row text and button
   are two TalkBack stops.
4. `mic_dot_title` (`heading()`) and `mic_dot`: the green dot and the Quick Settings switch.
5. A full-width outlined button `mic_privacy` opening `Settings.ACTION_PRIVACY_SETTINGS`, falling
   back to `Settings.ACTION_SETTINGS` through `MainActivity.openSettings`.
6. `mic_limit` in the quiet text color.

The count and list are not a live region. A home-screen outlined button `action_mic`, next to
`action_about`, opens the page in every state (it does not depend on protection).

### Strings (Danish in `values/`, English in `values-en/`; pass `customer-words` before the PR)

| Key | Danish | English |
|---|---|---|
| action_mic | Hvilke apps må bruge mikrofonen? | Which apps may use the microphone? |
| mic_title | Mikrofonen | The microphone |
| mic_back | Tilbage | Back |
| mic_intro | Disse apps har lov til at bruge mikrofonen. Det betyder ikke, at de lytter. Fjern lov fra de apps, der ikke har brug for den. | These apps are allowed to use the microphone. That does not mean they are listening. Take it away from apps that don't need it. |
| mic_loading | Finder apps … | Finding apps … |
| mic_none | Ingen af dine apps har lov til at bruge mikrofonen. | None of your apps may use the microphone. |
| mic_count | %1$d apps har lov | %1$d apps are allowed |
| mic_open | Fjern lov | Remove access |
| mic_open_spoken | Åbn indstillinger for %1$s og fjern mikrofonen | Open settings for %1$s and remove the microphone |
| mic_dot_title | Se det, når det sker | See it when it happens |
| mic_dot | Når en app bruger mikrofonen, viser Android en grøn prik øverst på skærmen. Træk ned fra toppen for at se hvilken app. Under hurtigindstillinger kan du slå mikrofonen helt fra. | When an app uses the microphone, Android shows a green dot at the top of the screen. Swipe down from the top to see which app. In Quick Settings you can turn the microphone off completely. |
| mic_privacy | Åbn Androids indstillinger for privatliv | Open Android's privacy settings |
| mic_limit | Guard kan ikke selv slå mikrofonen fra eller se, hvornår den bruges; det kan kun Android. Apps uden ikon på startskærmen er ikke med på listen. | Guard can't turn the microphone off or see when it is used; only Android can. Apps without an icon on the home screen are not on this list. |

`mic_count` becomes a `<plurals>` resource (one / other) in both languages.

## Permissions

None added. `RECORD_AUDIO` is **not** requested: Guard only reads which apps hold it. No
`QUERY_ALL_PACKAGES`: the existing launcher `<queries>` is enough, and its limit is said on the page.

## Limits (stated, not solved)

- Apps without a launcher icon (some system services and background apps) are not visible to Guard
  and not listed.
- Guard cannot tell when or how often an app used the microphone; Android's privacy dashboard
  (Android 12+) can, and `mic_privacy` leads there.
- Android 9 and later already stops apps in the background from recording unless they show a
  notification; Android 12 and later adds the green dot and the switch.

## Files

- `mic/MicApps.kt` (new, Android-free), `mic/MicAccess.kt` (new).
- `ui/MicScreen.kt` (new), `ui/HomeScreen.kt` or `ui/PromisesSection.kt` (the `action_mic` button,
  wherever `action_about` lives), `MainActivity.kt` (the `Screen` enum, the opener intents),
  `res/values/strings.xml`, `res/values-en/strings.xml`.
- `README.md`, `llms.txt`, store texts under `fastlane/` and `website/`: sweep for the feature list
  only after the owner approves the wording.

## Acceptance tests (JVM, offline)

- `mic/MicAppsTest`: `sortsByLabelIgnoringCase`; `samePackageTwiceIsListedOnce`; `dropsGuardItself`;
  `emptyInEmptyOut`.
- `ui/` (wherever the home button's model is tested): `micButtonShownInEveryState`.
- `ContrastTest` unchanged and passing. `./gradlew buildSmoke --no-daemon` is the gate.

## Checked by hand on the owner's phone (not part of the gate)

With TalkBack: open the page from home; the count matches Android's own Settings → Privacy →
Permission manager → Microphone list for launcher apps; "Fjern lov" on one app opens its app-info
page; remove the microphone there, go back, and the app is gone from the list; the privacy button
opens Android's privacy page; 200% font size wraps without clipping.

## Out of scope

Blocking or muting the microphone, detecting live recording, a notification when an app records,
the camera or location (a later spec could list them the same way), the speaker question (a phone's
speaker cannot be used as a microphone by an app; ultrasonic beacons still need a microphone, which
this list covers).
