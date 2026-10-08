plugins {
    id("com.android.application")
    kotlin("android")
    kotlin("plugin.compose")
}

android {
    namespace = "digi.wear"
    compileSdk = 36

    defaultConfig {
        applicationId = "digi.wear"
        minSdk = 33 // Wear OS 4 (required by the Watch Face Push library)
        targetSdk = 36
        versionCode = 1
        versionName = "0.1"
    }

    // Game data: use the project-root assets/ as-is + third-party notices (src/main/assets/licenses.txt) + the watch face template APK (copied from :wearFace at build time)
    sourceSets["main"].assets.srcDirs(rootProject.file("assets"), "src/main/assets", layout.buildDirectory.dir("generated/faceTemplate"))

    buildTypes {
        release {
            // Shrinking: strip unused code and resources (mostly Glide, Guava, etc. pulled in by the validator)
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Personal install (replace with a separate key for Play distribution)
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    buildFeatures {
        compose = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(project(":shared"))
    implementation(platform("androidx.compose:compose-bom:2025.12.01"))
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.wear.compose:compose-foundation:1.5.6")
    implementation("androidx.wear.compose:compose-material3:1.5.6")
    implementation("androidx.wear.watchface:watchface-complications-data-source-ktx:1.2.1")
    // Watch face replacement (Wear OS 6+): install/update, validation token, APK signing on the watch
    implementation("androidx.wear.watchfacepush:watchfacepush:1.0.0")
    implementation("com.google.android.wearable.watchface.validator:validator-push-android:1.1.0-alpha01") {
        // Code-generation tools (compile-time only) leak into the runtime dependencies -> exclude (shrinking)
        exclude(group = "com.google.auto.value", module = "auto-value")
    }
    implementation("com.android.tools.build:apksig:8.13.2")
}

// Watch face (WFF) template: the :wearFace debug APK goes into the app assets. On the watch only the images are swapped and the APK is re-signed (FaceBuilder)
val copyFaceTemplate by tasks.registering(Copy::class) {
    dependsOn(":wearFace:assembleDebug")
    from(project(":wearFace").layout.buildDirectory.file("outputs/apk/debug/wearFace-debug.apk"))
    into(layout.buildDirectory.dir("generated/faceTemplate"))
    rename { "face_template.apk" }
}
tasks.named("preBuild") { dependsOn(copyFaceTemplate) }
