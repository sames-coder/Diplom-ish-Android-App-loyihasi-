plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kapt)
    id("com.google.gms.google-services")
}

android {
    namespace = "dev.samandar.uzpostCourier"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.samandar.uzpostCourier"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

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



    implementation("com.google.firebase:firebase-storage")
    // (Agar qizil chizsa, oxiriga versiyasini qo'shing: implementation("com.google.firebase:firebase-storage:20.3.0") )

    // 🔥 2. CameraX (Kamerani ochish va rasmga olish uchun)
    val camerax_version = "1.3.1"
    implementation("androidx.camera:camera-core:$camerax_version")
    implementation("androidx.camera:camera-camera2:$camerax_version")
    implementation("androidx.camera:camera-lifecycle:$camerax_version")
    implementation("androidx.camera:camera-view:$camerax_version")
    implementation("androidx.camera:camera-extensions:$camerax_version")

    // 🔥 3. Google Play Services Location (GPS lokatsiyani ushlash uchun)
    implementation("com.google.android.gms:play-services-location:21.1.0")



    implementation("com.google.mlkit:barcode-scanning:17.2.0")




    implementation("com.github.Madaminof:UzValidator:1.0.1")



}