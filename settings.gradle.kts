rootProject.name = "yakmpwa"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

include(":core")
include(":coreUI")
include(":feature:current:shared")
include(":feature:current:client")
include(":feature:history:shared")
include(":feature:history:client")
include(":feature:precipitation:shared")
include(":feature:precipitation:client")
include(":app:sharedUI")
include(":app:androidApp")
include(":app:desktopApp")
include(":app:webApp")
