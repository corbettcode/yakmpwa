# yakmpwa
Generated Kotlin Multiplatform project (Compose Multiplatform UI).

Targets: Android, iOS, Desktop (JVM), Web (JS + Wasm)
Libraries: arrow, datetime, kermit, koin, kotest, ktor, serialization

## Setup
Includes the Gradle 9.9.0 wrapper: run `./gradlew` (or `gradlew.bat` on Windows); no Gradle install needed.

## Structure
Follows the [recommended KMP project structure](https://kotlinlang.org/docs/multiplatform/multiplatform-project-recommended-structure.html):
entry points are separate modules, shared code is split into logic and UI.

```
core/                       shared kernel used by every slice (logging, errors), no UI
coreUI/                     UI kernel used by every slice: the Feature contract the app shell renders
feature/
  <slice>/                  one directory per vertical slice, package <pkg>.<slice>, split by where it runs
    shared/                 KMP, every target
      domain/               entities, repository interfaces, use cases (no framework imports)
      data/                 repository implementations, wire DTOs
    client/                 KMP + Compose, client targets only
      presentation/         UI state + Compose screens
      <Slice>Feature.kt     slice composition root for the app shell
  (current)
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

## Run
- Desktop: `./gradlew :app:desktopApp:run`
- Android: `./gradlew :app:androidApp:installDebug`
- Web (Wasm): `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
- Web (JS): `./gradlew :app:webApp:jsBrowserDevelopmentRun`
- iOS: see `app/iosApp/README.md`
- Tests: `./gradlew allTests`
