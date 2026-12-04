import java.util.Properties
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.printerstruk.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.printerstruk.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 12
        versionName = "2.1"
    }

    // Kunci tanda tangan tetap: APK baru dari GitHub bisa dipasang menimpa versi lama.
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    // Release signing: isi app/keystore.properties dan letakkan keystore di folder app/.
    // File rahasia tidak disertakan di ZIP dan diabaikan Git.
    val releasePropsFile = rootProject.file("app/keystore.properties")
    val releaseProps = Properties()
    if (releasePropsFile.exists()) {
        releasePropsFile.inputStream().use { releaseProps.load(it) }
    }

    signingConfigs {
        if (releasePropsFile.exists()) {
            create("release") {
                storeFile = file(releaseProps.getProperty("storeFile"))
                storePassword = releaseProps.getProperty("storePassword")
                keyAlias = releaseProps.getProperty("keyAlias")
                keyPassword = releaseProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            if (releasePropsFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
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

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("com.google.android.material:material:1.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    // Membuat gambar QR code & barcode
    implementation("com.google.zxing:core:3.5.3")
    // Scan barcode dengan kamera HP
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")
    // OCR lokal untuk membaca struk cetak; hasil tetap bisa dikoreksi sebelum disimpan.
    implementation("com.google.mlkit:text-recognition:16.0.1")
}
