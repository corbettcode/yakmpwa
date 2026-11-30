import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    android {
        namespace = "com.corbettcode.yakmpwa.ui"
        compileSdk = 37
        minSdk = 24
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }
    listOf(iosArm64(), iosSimulatorArm64()).forEach { iosTarget ->
        iosTarget.binaries.framework {
            // The name Swift code imports.
            baseName = "sharedUI"
            isStatic = true
        }
    }
    jvm()
    js { browser() }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs { browser() }

    sourceSets {
        commonMain.dependencies {
            api(projects.coreUI)
            implementation(projects.feature.current.client)
            implementation(projects.feature.history.client)
            implementation(projects.feature.precipitation.client)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.koin.compose)
            implementation(libs.koin.composeViewmodel)
        }
    }
}

// No tests here yet. Compose's web UI-test check (CMP-4906) needs an executable target and would fail
// `allTests`; remove this when adding Compose UI tests, and bundle them as that check describes.
tasks
    .matching {
        it.name.startsWith("checkComposeUiTestConfigurationFor")
    }
    .configureEach {
        enabled = false
    }
