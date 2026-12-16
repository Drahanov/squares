plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.androidLibrary)
}
kotlin {
    androidTarget()
    jvm("desktop")
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "SampleShared"
            isStatic = true
        }
    }
    sourceSets {
        commonMain.dependencies {
            api(project(":squares-ui"))
            api(project(":squares-rules"))
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
        }
    }
}
android {
    namespace = "dev.squares.sample.shared"
    compileSdk = 36
    defaultConfig { minSdk = 26 }
}
