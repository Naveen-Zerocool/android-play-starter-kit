plugins {
    alias(libs.plugins.{{PROJECT_SLUG}}.android.library)
    alias(libs.plugins.{{PROJECT_SLUG}}.hilt)
}

android {
    namespace = "{{PACKAGE}}.core.common"
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
}
