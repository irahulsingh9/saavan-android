import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) keystorePropsFile.inputStream().use { stream -> load(stream) }
}

val localPropsFile = rootProject.file("local.properties")
val localProps = Properties().apply {
    if (localPropsFile.exists()) localPropsFile.inputStream().use { stream -> load(stream) }
}

// Release base URL is only a fallback: the user enters the server link on the login screen
// and it is saved on the device. Optional build-time default: saavan.releaseApiBaseUrl
// in local.properties (gitignored), or env SAAVAN_RELEASE_API_BASE_URL.
val releaseApiBaseUrl = (
    localProps.getProperty("saavan.releaseApiBaseUrl")
        ?: System.getenv("SAAVAN_RELEASE_API_BASE_URL")
        ?: ""
).trimEnd('/')

android {
    namespace = "com.saavan.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.saavan.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 5
        versionName = "0.1.4"

        // Debug default: 10.0.2.2 is the host machine from the Android emulator.
        // Debug builds allow local HTTP only for this host (see src/debug network config).
        val debugApiBaseUrl = localProps.getProperty("saavan.debugApiBaseUrl")?.trimEnd('/')
            ?: "http://10.0.2.2:8081"
        buildConfigField("String", "API_BASE_URL", "\"$debugApiBaseUrl\"")
    }

    signingConfigs {
        if (keystorePropsFile.exists()) {
            create("release") {
                storeFile = file(keystoreProps["storeFile"] as String)
                storePassword = keystoreProps["storePassword"] as String
                keyAlias = keystoreProps["keyAlias"] as String
                keyPassword = keystoreProps["keyPassword"] as String
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Release builds only talk HTTPS.
            buildConfigField("String", "API_BASE_URL", "\"$releaseApiBaseUrl\"")
            if (keystorePropsFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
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
    // Media3 ExoPlayer + HTTP cache: Range-aware, edge-cache friendly, survives cold starts/slow links.
    val media3Version = "1.4.1"
    implementation("androidx.media3:media3-exoplayer:$media3Version")
    implementation("androidx.media3:media3-datasource:$media3Version")
    implementation("androidx.media3:media3-database:$media3Version")
}
