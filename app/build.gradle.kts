import java.net.URI
import java.util.Properties

plugins {
    // AGP 9.x provides built-in Kotlin support; applying kotlin-android as well
    // would fail with "extension already registered with name 'kotlin'".
    alias(libs.plugins.android.application)
}

val localProperties = Properties().apply {
    providers.fileContents(rootProject.layout.projectDirectory.file("local.properties"))
        .asText.orNull?.reader()?.use { load(it) }
}
val onlineStatsBaseUrl = localProperties.getProperty("onlineStats.baseUrl")
    ?.trim()?.takeIf { it.isNotEmpty() }
    ?: "https://raw.githubusercontent.com/Michael-Dolgov/Mobile-Development/main/"
val onlineStatsUri = URI(onlineStatsBaseUrl.trimEnd('/') + "/")
require(onlineStatsUri.scheme == "https" && onlineStatsUri.host != null &&
    onlineStatsUri.rawUserInfo == null && onlineStatsUri.rawQuery == null && onlineStatsUri.rawFragment == null) {
    "onlineStats.baseUrl must be an HTTPS base URL without credentials, query, or fragment."
}

android {
    namespace = "com.example.game2048"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.game2048"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "ONLINE_STATS_BASE_URL", "\"${onlineStatsUri.toASCIIString()}\"")
    }

    buildFeatures {
        buildConfig = true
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
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.livedata)
    implementation(libs.androidx.viewmodel.savedstate)
    implementation(libs.androidx.viewmodel.ktx)
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.gson)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
