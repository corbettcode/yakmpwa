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