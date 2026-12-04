plugins {
    alias(libs.plugins.{{PROJECT_SLUG}}.android.library)
    alias(libs.plugins.{{PROJECT_SLUG}}.android.library.compose)
}

android {
    namespace = "{{PACKAGE}}.core.ui"
}

dependencies {
    api(projects.core.designsystem)
    api(projects.core.model)
}
