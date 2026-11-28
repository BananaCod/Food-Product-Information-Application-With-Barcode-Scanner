plugins {
    id("com.android.application")
}

android {
    namespace = "pl.pg.foodscanner"
    compileSdk = 36

    defaultConfig {
        applicationId = "pl.pg.foodscanner"
        minSdk = 26          // Android 8.0
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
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

dependencies {
    // podstawowa biblioteka Androida
    implementation("androidx.appcompat:appcompat:1.7.1")

    // skaner kodów kreskowych
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    // komunikacja z serwerem REST + JSON
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")

    // wczytywanie zdjęć produktów z internetu
    implementation("com.github.bumptech.glide:glide:4.16.0")
}