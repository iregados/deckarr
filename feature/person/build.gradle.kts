plugins {
    alias(libs.plugins.deckarr.compose.library)
}

kotlin {
    android {
        namespace = "com.iregados.deckarr.feature.person"
        androidResources.enable = true
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core)
            implementation(projects.api.common)
            implementation(projects.api.radarr)
            implementation(projects.api.sonarr)
            implementation(projects.api.tmdb)
        }
    }
}
