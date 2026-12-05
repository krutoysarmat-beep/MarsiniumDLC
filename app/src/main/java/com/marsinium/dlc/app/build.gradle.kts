
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.marsinium.dlc"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.marsinium.dlc"
        minSdk = 31
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}
