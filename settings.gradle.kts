rootProject.name = "Deckarr"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2")
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2")
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

include(
    ":core",
    ":androidApp",
    ":api:common",
    ":api:radarr",
    ":api:sonarr",
    ":api:bazarr",
    ":api:transmission",
    ":api:qbittorrent",
    ":api:tmdb",
    ":feature:downloads",
    ":feature:library",
    ":feature:movies",
    ":feature:person",
    ":feature:releases",
    ":feature:series",
    ":feature:navigation",
    ":feature:search",
    ":feature:settings",
    ":feature:subtitles",
    ":feature:image_viewer",
)