// Project-level build.gradle.kts
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false // Buni qo'shish shart!
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.hilt.android) apply false   // Hilt poydevori
    alias(libs.plugins.kapt) apply false           // Annotation processor poydevori

    id("com.google.gms.google-services") version "4.4.1" apply false
}