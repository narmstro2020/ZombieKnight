import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// The desktop app: the same game and the same screen as the Android app, in a window.
// It compiles the app module's `game` and `ui` packages straight from their folders
// (no copies) and reads the same pictures, sounds and fonts off the classpath.
//
//   Run it:      gradlew :desktop:run
//   Package it:  gradlew :desktop:packageMsi      (a Windows installer, in desktop/build/compose)

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
    sourceSets {
        val main by getting {
            kotlin.srcDir("../app/src/main/java/com/example/zombieknight/game")
            kotlin.srcDir("../app/src/main/java/com/example/zombieknight/ui")
            resources.srcDir("../app/src/main/res/drawable-nodpi")   // the pictures, by resource name
            resources.srcDir("../app/src/main/assets")               // sounds/
            resources.srcDir("../app/src/main/res/font")             // pixel.ttf, poultrygeist.ttf
        }
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    // GameScreen pauses the game with LifecycleEventEffect; this is the same API for a window.
    implementation(libs.jetbrains.lifecycle.runtime.compose)
}

compose.desktop {
    application {
        mainClass = "com.example.zombieknight.desktop.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Msi)
            packageName = "ZombieKnight"
            packageVersion = "1.0.0"
        }
    }
}
