plugins {
    alias(libs.plugins.{{PROJECT_SLUG}}.android.feature)
}

android {
    namespace = "{{PACKAGE}}.feature.home"
}

dependencies {
    implementation(projects.core.data)
}
