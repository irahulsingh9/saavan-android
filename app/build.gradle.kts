plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.saavan.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.saavan.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"

        // 10.0.2.2 is the host machine from the Android emulator.
        // Change this to your PC LAN IP when testing on a real phone.
        buildConfigField("String", "API_BASE_URL", "\"http://10.0.2.2:8081\"")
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

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
}
