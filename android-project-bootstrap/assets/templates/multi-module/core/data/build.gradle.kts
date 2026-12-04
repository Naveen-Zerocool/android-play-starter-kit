plugins {
    alias(libs.plugins.{{PROJECT_SLUG}}.android.library)
    alias(libs.plugins.{{PROJECT_SLUG}}.hilt)
}

android {
    namespace = "{{PACKAGE}}.core.data"
}

dependencies {
    api(projects.core.model)
    implementation(projects.core.common)
    implementation(projects.core.database)
    implementation(projects.core.datastore)
    implementation(projects.core.network)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(projects.core.testing)
}
