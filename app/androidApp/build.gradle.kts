plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

android {
    namespace = "com.corbettcode.yakmpwa.app.android"
    compileSdk = 37
    defaultConfig {
        applicationId = "com.corbettcode.yakmpwa"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(projects.app.sharedUI)
    implementation(libs.androidx.activity.compose)
}