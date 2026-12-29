plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.tapcopy.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.tapcopy.app"
        minSdk = 26
        targetSdk = 32
        versionCode = 1
        versionName = "0.1.0"
    }
}
