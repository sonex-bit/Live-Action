plugins {
    id("com.android.application")
}

android {
    namespace = "com.liveaction.tracker"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.liveaction.tracker"
        minSdk = 24
        targetSdk = 34
        versionCode = 11
        versionName = "2.4.2"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
