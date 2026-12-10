plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.zombieknight"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.zombieknight"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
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
    }
}

dependencies {
    // The Compose BOM picks matching versions of every Compose library below.
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.foundation)          // Canvas, Box, pointerInput
    implementation(libs.androidx.compose.material3)           // Text
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.core.ktx)                    // WindowInsetsControllerCompat
    implementation(libs.androidx.lifecycle.viewmodel.compose) // GameViewModel
    implementation(libs.androidx.lifecycle.runtime.compose)   // LifecycleEventEffect

    // @Preview: the annotation ships in the app, the renderer only in debug builds.
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
