package {{PACKAGE}}.buildlogic

import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** Applies the Compose compiler plugin and the Compose BOM + tooling dependencies. */
internal fun Project.configureCompose() {
    pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
    val bom = libs.lib("androidx-compose-bom")
    dependencies {
        add("implementation", platform(bom))
        add("implementation", libs.lib("androidx-compose-ui-tooling-preview"))
        add("debugImplementation", libs.lib("androidx-compose-ui-tooling"))
        add("testImplementation", platform(bom))
        add("androidTestImplementation", platform(bom))
    }
}
