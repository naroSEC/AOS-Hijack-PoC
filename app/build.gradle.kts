plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.taskhijack.poc"
    // 컴파일에는 로컬에 설치된 플랫폼(android-36)을 사용한다.
    // (AndroidX/Material 최신 버전이 compileSdk 34+ 를 요구하며, 로컬 SDK에는 34가 없고 36이 설치되어 있음)
    compileSdk = 36

    defaultConfig {
        applicationId = "com.taskhijack.poc"

        // Task Hijacking(StrandHogg) 취약점 재현 조건:
        // Android 11(API 30) 미만을 대상으로 하므로 minSdk 를 30 미만으로 설정한다.
        minSdk = 21
        targetSdk = 34

        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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
        viewBinding = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
}
