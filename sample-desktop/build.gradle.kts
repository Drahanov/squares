plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}
kotlin {
    jvm()
    sourceSets {
        jvmMain.dependencies {
            implementation(project(":sample-shared"))
            implementation(project(":squares-ui"))
            implementation(project(":squares-rules"))
            implementation(compose.desktop.currentOs)
            implementation(compose.material3)
        }
    }
}
compose.desktop {
    application { mainClass = "MainKt" }
}
