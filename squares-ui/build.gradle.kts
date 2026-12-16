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
            implementation(compose.foundation)
            implementation(compose.ui)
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
