// Digimon watch face (Watch Face Format): an APK with only XML and images. No code
plugins {
    id("com.android.application")
}

android {
    namespace = "digi.wear.watchface"
    compileSdk = 36

    defaultConfig {
        // Watch Face Push rule: <app package>.watchfacepush.<name>
        applicationId = "digi.wear.watchfacepush.digivice"
        minSdk = 33 // WFF v1 (Wear OS 4)
        targetSdk = 36
        versionCode = 1
        versionName = "0.1"
    }
}
