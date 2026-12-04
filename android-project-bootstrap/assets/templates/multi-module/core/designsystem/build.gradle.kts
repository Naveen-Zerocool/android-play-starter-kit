plugins {
    alias(libs.plugins.{{PROJECT_SLUG}}.android.library)
    alias(libs.plugins.{{PROJECT_SLUG}}.android.library.compose)
}

android {
    namespace = "{{PACKAGE}}.core.designsystem"
}

dependencies {
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.material.icons.core)
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.ui.tooling.preview)
}
