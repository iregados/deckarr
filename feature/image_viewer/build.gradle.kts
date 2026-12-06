plugins {
    alias(libs.plugins.deckarr.compose.library)
}

kotlin {
    android {
        namespace = "com.iregados.deckarr.feature.image_viewer"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core)
        }
    }
}
