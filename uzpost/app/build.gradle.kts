import java.util.Properties

val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localProperties.load(localPropertiesFile.inputStream())
}
kapt {
    correctErrorTypes = true
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kapt)
    id("com.google.gms.google-services")
    id("kotlin-parcelize")
}

android {
    namespace = "dev.samandar.uzpost"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.samandar.uzpost"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"


        manifestPlaceholders["mapsApiKey"] = localProperties.getProperty("MAPS_API_KEY") ?: ""

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        compose = true
    }
}

dependencies {
    // Sizning dependencylaringiz (o'zgarishsiz)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.material.icons.extended)
    implementation(libs.navigation.compose)
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    kapt(libs.room.compiler)
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.maplibre.android) // Endi bu 11.5.1 ni oladi
    implementation(libs.coroutines.android)
    implementation(libs.okhttp.logging)
    implementation(libs.play.services.location)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")


    implementation(libs.hilt.navigation.compose)
    // Navigation & ViewModel
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    // Material 3 Icons (Xarita tugmalari uchun kerak bo'ladi)
    implementation("androidx.compose.material:material-icons-extended:1.7.6")


    implementation(libs.accompanist.permissions)



    implementation("androidx.camera:camera-camera2:1.3.1")
    implementation("com.google.ar:core:1.41.0")

    // ── ARCore (Phase 2 – AR Ruler) ───────────────────────────────────────────
    implementation("com.google.ar:core:1.46.0")
    implementation("io.github.sceneview:arsceneview:2.2.1")  // high-level ARCore wrappe

    implementation("androidx.compose.material:material-icons-extended:1.6.0")

    implementation("io.github.sceneview:arsceneview:2.2.1")


    implementation("io.coil-kt:coil-compose:2.4.0")



    // Firebase BoM (Bill of Materials) - barcha versiyalarni avtomat moslaydi
    implementation(platform("com.google.firebase:firebase-bom:32.8.0"))

    // Firestore (Ma'lumotlar bazasi)
    implementation("com.google.firebase:firebase-firestore")

    // Coroutines bilan Firebase'ni qotmasdan (async) ishlatish uchun
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")


    implementation("com.google.maps.android:maps-compose:4.3.0")
    implementation("com.google.android.gms:play-services-maps:18.2.0")

    implementation("com.journeyapps:zxing-android-embedded:4.3.0")


    implementation(platform("com.google.firebase:firebase-bom:33.1.0"))

    // Firebase Authentication (SMS Auth uchun)
    implementation("com.google.firebase:firebase-auth-ktx")

    // Cloud Firestore (Mijoz ma'lumotlarini saqlash uchun)
    implementation("com.google.firebase:firebase-firestore-ktx")

    // --- QR-KOD GENERATORI (ZXing) ---
    // Mijoz ekranida Pochta-ID QR-kodini chizish uchun
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    // --- GOOGLE ML KIT (Agar kuryer ilovasi bo'lsa) ---
    // QR-kodni skanerlash (o'qish) uchun
    implementation("com.google.mlkit:barcode-scanning:17.2.0")

    // --- DAGGER HILT (DI uchun) ---
    implementation("com.google.dagger:hilt-android:2.51.1")
    kapt("com.google.dagger:hilt-compiler:2.51.1")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")



}