plugins {
    alias(libs.plugins.{{PROJECT_SLUG}}.android.library)
}

android {
    namespace = "{{PACKAGE}}.core.testing"
}

dependencies {
    api(projects.core.data)
    api(projects.core.model)
    api(libs.junit4)
    api(libs.kotlinx.coroutines.test)
    api(libs.turbine)
    api(libs.truth)
}
