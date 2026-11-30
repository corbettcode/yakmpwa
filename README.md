# yakmpwa
A weather app built with Kotlin Multiplatform and Compose Multiplatform, using data from [Open-Meteo](https://open-meteo.com/)
(no API key needed).

Targets: Android, iOS, Desktop (JVM), Web (JS + Wasm)
Libraries: arrow, datetime, kermit, koin, kotest, ktor, serialization

<p align="center">
  <img src="docs/screenshots/home-current.png" alt="First screen for New York: current conditions, detail tiles, and sunrise and sunset" width="300">
  &nbsp;
  <img src="docs/screenshots/home.png" alt="Whole home screen for New York: current conditions, sunrise and sunset, local forecast and air quality" width="300">
</p>

## Features
The home screen (`feature/current`) shows the weather for one location:

- **Current conditions**: temperature, condition with a drawn icon, today's high/low, feels-like, and tiles for humidity,
  wind, gusts, precipitation, cloud cover and pressure. The background follows the condition and day/night.
- **Local forecast**: the next 24 hours (time, icon, chance of rain, temperature) and a 7-day list with each day's
  low/high on a shared weekly scale.
- **Sunrise & sunset**: today's times, length of daylight, an arc showing where the sun is now, and a countdown to the
  next sunrise or sunset.
- **Air quality**: the US AQI with its EPA band, colour scale and health advice, plus PM2.5, PM10, ozone, nitrogen
  dioxide, sulfur dioxide and carbon monoxide. It comes from a separate Open-Meteo service, so if it fails only this
  section says so.
- **Location**: defaults to New York, NY. Tap the location name or **Change** to search for a city (Open-Meteo geocoding);
  **Use default** goes back to New York.
- **Remembered choice**: the selected location is saved through `core`'s `PreferenceStore`: a cookie on web
  (`yakmpwa_location`, one year, `SameSite=Lax`), SharedPreferences on Android, NSUserDefaults on iOS and
  `java.util.prefs` on desktop.

Units are imperial (°F, mph, in, inHg) for every location; change `UnitSystem.DEFAULT` for metric. The default location
is `Location.DEFAULT`.

All requests go to `api.open-meteo.com`, `air-quality-api.open-meteo.com` and `geocoding-api.open-meteo.com`; there is no backend of our own.

## Setup
Includes the Gradle 9.9.0 wrapper: run `./gradlew` (or `gradlew.bat` on Windows); no Gradle install needed.

## Structure
Follows the [recommended KMP project structure](https://kotlinlang.org/docs/multiplatform/multiplatform-project-recommended-structure.html):
entry points are separate modules, shared code is split into logic and UI.

```
core/                       shared kernel used by every slice (logging, errors, PreferenceStore), no UI
coreUI/                     UI kernel used by every slice: the Feature contract the app shell renders
feature/
  <slice>/                  one directory per vertical slice, package <pkg>.<slice>, split by where it runs
    shared/                 KMP, every target
      domain/               entities, repository interfaces, use cases (no framework imports)
      data/                 repository implementations, wire DTOs
    client/                 KMP + Compose, client targets only
      presentation/         UI state + Compose screens
      <Slice>Feature.kt     slice composition root for the app shell
  current/                  home screen: current conditions, local forecast, air quality, location picker
app/
  sharedUI/                 Compose app shell (App, AppFeatures: registry of slices), depends on every feature/<slice>/client
  androidApp/               Android entry point
  desktopApp/               desktop (JVM) entry point
  webApp/                   web entry point (JS + Wasm, shared webMain)
  iosApp/                   Xcode host app, imports the `sharedUI` framework
```
Dependency rule: presentation -> domain <- data <- server. Slices must not import each other; share through `core`.

Each slice is a directory under `feature/` with its own `shared`, `client` and `server` modules (`:feature:<slice>:shared` etc.),
all in one package, so the apps carry no server code and the server no Compose. Slices depend only on `core` (and `coreUI`), never on each other.

Platform entry points use the package `com.corbettcode.yakmpwa.app.<platform>`.

Android has no global context, so `MainActivity` calls `installPreferenceStore(this)` before `setContent`; keep that call
if you add another entry activity.

## Run
- Desktop: `./gradlew :app:desktopApp:run`
- Android: `./gradlew :app:androidApp:installDebug`
- Web (Wasm): `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
- Web (JS): `./gradlew :app:webApp:jsBrowserDevelopmentRun`
- iOS: see `app/iosApp/README.md`
- Tests: `./gradlew allTests`
- Screenshot: `./gradlew :app:desktopApp:screenshot` renders the desktop app offscreen (no window needed) with live data
  for the default location and overwrites both images in `docs/screenshots`: `home-current.png` (the first screen,
  through sunrise & sunset) and `home.png` (the whole page). It uses an empty preferences folder, so a
  location you saved while running the app never appears in the image.
