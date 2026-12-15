plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
}
kotlin {
    explicitApi()
    androidTarget()
    jvm("desktop")
    iosX64(); iosArm64(); iosSimulatorArm64()
    sourceSets {
        commonMain.dependencies { api(project(":squares-model")) }
        commonTest.dependencies { implementation(kotlin("test")) }
    }
}
android {
    namespace = "dev.squares.rules"
    compileSdk = 36
    defaultConfig { minSdk = 26 }
}
