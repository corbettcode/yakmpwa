import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

// Every slice has shared/client/server modules: a unique group and name keep their jars and Kotlin modules apart.
group = "com.corbettcode.yakmpwa.precipitation"
base { archivesName.set("feature-precipitation-client") }

kotlin {
    android {
        namespace = "com.corbettcode.yakmpwa.precipitation.client"
        compileSdk = 37
        minSdk = 24
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }
    iosArm64()
    iosSimulatorArm64()
    jvm()
    js { browser() }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs { browser() }

    sourceSets {
        commonMain.dependencies {
            api(projects.feature.precipitation.shared)
            api(projects.coreUI)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.koin.composeViewmodel)
            implementation(libs.koin.coreViewmodel)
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
