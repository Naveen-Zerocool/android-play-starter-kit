plugins {
    alias(libs.plugins.{{PROJECT_SLUG}}.android.library)
    alias(libs.plugins.{{PROJECT_SLUG}}.android.room)
    alias(libs.plugins.{{PROJECT_SLUG}}.hilt)
}

android {
    namespace = "{{PACKAGE}}.core.database"
}

dependencies {
    api(projects.core.model)
}
