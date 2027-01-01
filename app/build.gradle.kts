plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

val bouwNummer = (System.getenv("LTC_BUILD_NUMBER") ?: "1").toInt()

android {
    namespace = "nl.ltc.blokker"
    compileSdk = 37

    defaultConfig {
        applicationId = "nl.ltc.blokker"
        minSdk = 33
        targetSdk = 36
        versionCode = bouwNummer
        versionName = "0.5.$bouwNummer"
    }

    // De echte sleutel staat niet in de repo. Zonder sleutel bouw je een testversie met de standaardsleutel van Android Studio;
    // die kan niet over een officiële versie heen worden gezet.
    val sleutel = rootProject.file(System.getenv("LTC_SLEUTEL") ?: "app/proef.p12")
    signingConfigs {
        if (sleutel.exists()) create("eigen") {
            storeFile = sleutel
            storePassword = System.getenv("LTC_SLEUTEL_WACHTWOORD")
            keyAlias = "proef"
            keyPassword = System.getenv("LTC_SLEUTEL_WACHTWOORD")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName(if (sleutel.exists()) "eigen" else "debug")
        }
    }

    // De lijsten worden rechtstreeks uit de APK gelezen
    androidResources { noCompress += "bin" }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures { compose = true; buildConfig = true }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.junit)
}
