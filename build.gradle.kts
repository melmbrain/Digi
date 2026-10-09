plugins {
    kotlin("multiplatform") version "2.2.21" apply false
    kotlin("plugin.serialization") version "2.2.21" apply false
    kotlin("android") version "2.2.21" apply false
    kotlin("plugin.compose") version "2.2.21" apply false
    id("com.android.application") version "8.13.2" apply false
    id("com.android.library") version "8.13.2" apply false
}

// Windows test JVMs cannot read the classpath when the project path contains Korean characters -> build outputs go to an ASCII path
if (rootDir.absolutePath.any { it.code > 127 }) {
    allprojects {
        layout.buildDirectory.set(File(System.getProperty("user.home"), ".digi-build/${project.path.replace(':', '_')}"))
    }
}
