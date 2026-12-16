plugins {
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.kotlinAndroid) apply false
    alias(libs.plugins.mavenPublish) apply false
}

// The three library modules are published to Maven Central; shared settings live in gradle.properties.
configure(listOf(project(":squares-model"), project(":squares-rules"), project(":squares-ui"))) {
    apply(plugin = "com.vanniktech.maven.publish")
    extensions.configure<com.vanniktech.maven.publish.MavenPublishBaseExtension> {
        publishToMavenCentral()
        // Without a key the artifacts can still be published locally; Maven Central rejects unsigned ones.
        if (providers.gradleProperty("signingInMemoryKey").isPresent) signAllPublications()
    }
}
