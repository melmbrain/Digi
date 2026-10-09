import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework

plugins {
    kotlin("multiplatform")
    kotlin("plugin.serialization")
    id("com.android.library")
}

kotlin {
    jvmToolchain(21)

    // For Windows unit tests
    jvm()

    // Wear OS
    androidTarget()

    // Apple Watch: Series 4~8 (arm64_32), Series 9+ on watchOS 26 (arm64), simulator.
    // Packed as one XCFramework for the SwiftUI app: ./gradlew :shared:assembleDigiCoreReleaseXCFramework (macOS only)
    val xcf = XCFramework("DigiCore")
    listOf(watchosArm64(), watchosDeviceArm64(), watchosSimulatorArm64()).forEach {
        it.binaries.framework {
            baseName = "DigiCore"
            isStatic = true
            xcf.add(this)
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

// Let JVM tests read assets/ at the project root
tasks.withType<Test>().configureEach {
    systemProperty("digi.assets", rootProject.file("assets").absolutePath)
}

android {
    namespace = "digi.core"
    compileSdk = 36
    defaultConfig {
        minSdk = 30
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

// Generate watch face images: ./gradlew :shared:generateFaceAssets -Pspecies=56
tasks.register<JavaExec>("generateFaceAssets") {
    group = "digi"
    val main = kotlin.jvm().compilations["main"]
    dependsOn(main.compileTaskProvider)
    classpath = files(main.output.allOutputs, main.runtimeDependencyFiles)
    mainClass.set("digi.tools.GenerateFaceKt")
    args(
        rootProject.file("assets").absolutePath,
        rootProject.file("wearFace/src/main/res").absolutePath,
        (project.findProperty("species") ?: "56").toString(),
        (project.findProperty("cell") ?: "10").toString(),
    )
}
