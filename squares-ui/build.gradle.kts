plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.androidLibrary)
}
kotlin {
    explicitApi()
    androidTarget()
    jvm("desktop")
    iosX64(); iosArm64(); iosSimulatorArm64()
    sourceSets {
        commonMain.dependencies {
            api(project(":squares-model"))
            // Modifier, Color, DrawScope and @Composable appear in the public API, so users get these too.
            api(compose.runtime)
            api(compose.ui)
            implementation(compose.foundation)
        }
        val desktopTest by getting {
            dependencies {
                implementation(kotlin("test"))
                implementation(project(":squares-rules"))
                implementation(compose.desktop.currentOs)
            }
        }
    }
}
android {
    namespace = "dev.squares.ui"
    compileSdk = 36
    defaultConfig { minSdk = 26 }
}
