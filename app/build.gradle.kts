plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.cart3r.wifighost"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.cart3r.wifighost"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}
