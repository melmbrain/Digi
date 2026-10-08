rootProject.name = "Digi"

pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        google()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        google()
        // Libraries used by the Watch Face Push validator (as specified by the official guide)
        maven {
            url = uri("https://jitpack.io")
            content {
                includeGroup("com.github.xgouchet")
                includeGroup("com.github.zjupure")
            }
        }
    }
}

include(":shared")
include(":wearApp")
include(":wearFace")
