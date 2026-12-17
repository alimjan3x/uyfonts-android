plugins {
    id("com.android.application")
}

android {
    namespace = "com.alimjan3x.uyfonts"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.alimjan3x.uyfonts"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"
        resValue("string", "app_version", "v$versionName")
    }

    androidResources {
        noCompress += listOf("ttf", "otf", "TTF", "OTF")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        viewBinding = true
        resValues = true
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.8.0")
    implementation("com.google.android.material:material:1.14.0")
    implementation("androidx.recyclerview:recyclerview:1.2.1")
    implementation("androidx.constraintlayout:constraintlayout:2.2.2")
    implementation("androidx.core:core:1.16.0")
}
