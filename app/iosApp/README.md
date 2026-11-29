# iOS host app
Xcode projects can't be generated reliably from text, so:
1. In Xcode create an iOS App named `iosApp` in this folder, then replace its Swift files with the ones here.
2. Add a Run Script build phase *before* "Compile Sources":
   `cd "$SRCROOT/../.." && ./gradlew :app:sharedUI:embedAndSignAppleFrameworkForXcode`
3. Set "User Script Sandboxing" to No and add `$(SRCROOT)/../sharedUI/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)` to Framework Search Paths.

Swift imports the framework as `sharedUI` (its `baseName` in `app/sharedUI/build.gradle.kts`).