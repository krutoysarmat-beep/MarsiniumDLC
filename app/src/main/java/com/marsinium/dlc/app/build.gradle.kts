plugins {
    id("com.android.application") version "8.9.2"
    id("org.jetbrains.kotlin.android") version "2.1.10"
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
