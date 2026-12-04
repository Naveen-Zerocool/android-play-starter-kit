import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import {{PACKAGE}}.buildlogic.configureKotlinJvm
import {{PACKAGE}}.buildlogic.lib
import {{PACKAGE}}.buildlogic.libs

/** `{{PROJECT_SLUG}}.jvm.library`: pure Kotlin/JVM module (no Android dependencies). */
class JvmLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.jvm")
        configureKotlinJvm()
        dependencies {
            add("testImplementation", libs.lib("junit4"))
            add("testImplementation", libs.lib("truth"))
        }
    }
}
