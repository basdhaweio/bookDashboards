plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "io.basdhaweio.library"
    compileSdk = 35

    defaultConfig {
        applicationId = "io.basdhaweio.library"
        minSdk = 26
        targetSdk = 35
        // CI bumps the version on every build so new APKs install over old ones.
        versionCode = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1
        versionName = "1.2"
    }

    // Committed keystore (standard well-known debug credentials, same file as
    // weatherTerminal) keeps the signature stable across CI runs so updates
    // install over the previous build without an uninstall.
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    // Two readers' apps from one source (2026-12-28; John: Shereen's link "doesn't go to
    // download the apk it just opens the dashboard"). "library" is John's app exactly as before
    // (same id, so it updates in place). "shereen" is Shereen's Library: her name, a purple icon,
    // the page opened on her (?reader=shereen) and no widget, whose data is John's. Its
    // resources live in src/shereen/. CI publishes library.apk and shereen-library.apk.
    flavorDimensions += "reader"
    productFlavors {
        create("library") {
            dimension = "reader"
        }
        create("shereen") {
            dimension = "reader"
            applicationIdSuffix = ".shereen"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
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
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.webkit:webkit:1.12.1")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
}
