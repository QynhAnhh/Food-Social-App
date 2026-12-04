import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.firebase.perf)
}

val localProps = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

// URL Backend chính thức trên Render (có thể override qua -PCOOKMATE_API_BASE_URL=... hoặc android/local.properties khi dev local)
val apiBaseUrl = (project.findProperty("COOKMATE_API_BASE_URL") as String?)
    ?: localProps.getProperty("COOKMATE_API_BASE_URL")
    ?: "https://food-social-app-0el2.onrender.com/api/v1"

// URL CookMate AI (FastAPI, ai/). Override qua -PCOOKMATE_AI_BASE_URL=... hoặc android/local.properties.
// - Debug mặc định: AI chạy local trên máy dev (emulator truy cập qua 10.0.2.2)
// - Release mặc định: service cookmate-ai-demo trên Render (yêu cầu Firebase ID Token)
val aiBaseUrlOverride = (project.findProperty("COOKMATE_AI_BASE_URL") as String?)
    ?: localProps.getProperty("COOKMATE_AI_BASE_URL")
val aiDebugBaseUrl = aiBaseUrlOverride ?: "http://10.0.2.2:8000"
val aiReleaseBaseUrl = aiBaseUrlOverride ?: "https://cookmate-ai-demo.onrender.com"

android {
    namespace = "com.foodsocial.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.foodsocial.app"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
        buildConfigField("String", "AI_BASE_URL", "\"$aiReleaseBaseUrl\"")
    }

    val keystorePropsFile = rootProject.file("keystore.properties")
    val keystoreProps = Properties().apply {
        if (keystorePropsFile.exists()) {
            keystorePropsFile.inputStream().use { load(it) }
        }
    }

    signingConfigs {
        create("release") {
            val storeFilePath = keystoreProps.getProperty("storeFile")
            if (!storeFilePath.isNullOrBlank()) {
                storeFile = rootProject.file(storeFilePath)
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField("String", "AI_BASE_URL", "\"$aiDebugBaseUrl\"")
        }
        release {
            if (keystorePropsFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation("androidx.compose.material:material-icons-extended:1.7.8")
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation("androidx.fragment:fragment:1.8.5")
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation.compose)

    // Firebase BoM & SDKs (Auth, Realtime DB, Remote Config, FCM, Analytics, Crashlytics, Performance)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.database)
    implementation(libs.firebase.config)
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.perf)

    // Google Sign-In (Credential Manager), Coroutines & HTTP client
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services)
    implementation(libs.google.id)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.okhttp)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
