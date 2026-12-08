plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

import java.util.Properties

// Release signing: Samir Pro Studio's shared release keystore, which lives
// in the SamirProPayments-Android project (see its release/keystore-info.txt
// — private, never commit publicly, never print the passwords).
// SAME keystore + SAME package name for every Spro Animate release:
// that is what makes in-place updates work (no uninstall ever).
// If the keystore is absent (fresh checkout), release builds stay unsigned
// and must be signed on the build machine before publishing.
val studioReleaseDir = file("/home/hatch/workspace/SamirProPayments-Android/release")
val releasePropsFile = File(studioReleaseDir, "keystore.properties")
val releaseProps = Properties().apply {
    if (releasePropsFile.exists()) releasePropsFile.inputStream().use { load(it) }
}

android {
    namespace = "com.samirprostudio.sproanimate"
    // Local SDK ships platforms 35/36 (no 34); AGP 8.5.2 compiles against 35
    // with the unsupported-compileSdk warning suppressed in gradle.properties.
    compileSdk = 35

    defaultConfig {
        applicationId = "com.samirprostudio.sproanimate"
        minSdk = 26
        targetSdk = 34
        // RELEASE RULE (standing): versionCode strictly increases on every
        // release, versionName moves with it, package + certificate never
        // change — updates always install cleanly in place.
        versionCode = 1
        versionName = "1.0.0"

        // Web app URL baked in at build time; override with
        //   ./gradlew assembleDebug -PwebAppUrl="https://…"
        // when the Muse artifact URL (not the VPS domain yet) is the target.
        buildConfigField("String", "WEB_APP_URL",
            "\"" + (project.findProperty("webAppUrl") as? String ?: "https://sproedit.samirprooofice.shop/") + "\"")
        buildConfigField("String", "UPDATE_CHECK_URL",
            "\"https://raw.githubusercontent.com/samirprostudio-dev/SproAnimate/main/version.json\"")
    }

    signingConfigs {
        create("release") {
            if (releasePropsFile.exists()) {
                storeFile = File(studioReleaseDir, releaseProps.getProperty("storeFile"))
                storePassword = releaseProps.getProperty("storePassword")
                keyAlias = releaseProps.getProperty("keyAlias")
                keyPassword = releaseProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            // Minify off: keeps the build bulletproof — the JS bridges
            // (SproAnimate JavascriptInterface) must never be obfuscated/
            // stripped, and this is a small single-activity WebView app.
            isMinifyEnabled = false
            isShrinkResources = false
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            isMinifyEnabled = false
        }
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // AndroidX only for the modern back-press + file-chooser result APIs.
    // (WebView, DownloadManager, AlertDialog, SharedPreferences are
    // framework; kotlin-stdlib is added by the Kotlin Android plugin.)
    implementation("androidx.activity:activity-ktx:1.9.2")
    implementation("androidx.core:core-ktx:1.13.1")
}
