import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(projects.app.sharedUI)
    implementation(compose.desktop.currentOs)
    implementation(libs.coroutines.swing)
    // The Ktor client logs through SLF4J; without a backend it prints "No SLF4J providers were found".
    runtimeOnly(libs.logback)
}

compose.desktop {
    application {
        mainClass = "com.corbettcode.yakmpwa.app.desktop.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "yakmpwa"
            packageVersion = "1.0.0"
        }
    }
}
// A separate source set so the screenshot renderer never ships in the desktop app.
val screenshot: SourceSet by sourceSets.creating
configurations[screenshot.implementationConfigurationName].extendsFrom(configurations.implementation.get())
configurations[screenshot.runtimeOnlyConfigurationName].extendsFrom(configurations.runtimeOnly.get())

tasks.register<JavaExec>("screenshot") {
    group = "documentation"
    description = "Renders the home screen with live Open-Meteo data to the PNGs in docs/screenshots."
    classpath = screenshot.runtimeClasspath
    mainClass = "com.corbettcode.yakmpwa.app.desktop.ScreenshotKt"
    val screenshots = rootDir.resolve("docs/screenshots")
    args(
        // Tall enough to show every section without scrolling.
        "${screenshots.resolve("home.png").absolutePath}=2140"
        // A phone-sized first screen: current conditions through sunrise & sunset, nothing below.
        , "${screenshots.resolve("home-current.png").absolutePath}=1040"
    )
    // An empty preferences root, so the image shows the default location and never the developer's saved one.
    val emptyPreferences = layout.buildDirectory.dir("tmp/screenshot-preferences").get().asFile
    doFirst {
        emptyPreferences.deleteRecursively()
        emptyPreferences.mkdirs()
    }
    jvmArgs("-Djava.util.prefs.userRoot=${emptyPreferences.absolutePath}")
    outputs.upToDateWhen { false }
}
