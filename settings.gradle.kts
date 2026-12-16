pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositories { google(); mavenCentral() }
}
rootProject.name = "squares"
include(":squares-model", ":squares-rules", ":squares-ui", ":sample-shared", ":sample-desktop", ":sample-android")
