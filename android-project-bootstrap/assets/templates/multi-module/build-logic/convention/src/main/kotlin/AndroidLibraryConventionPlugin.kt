import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import {{PACKAGE}}.buildlogic.configureAndroidLibrary
import {{PACKAGE}}.buildlogic.lib
import {{PACKAGE}}.buildlogic.libs

/** `{{PROJECT_SLUG}}.android.library`: AGP library with shared SDK levels, Java/Kotlin targets and test deps. */
class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.library")
        extensions.configure<LibraryExtension> { configureAndroidLibrary(this) }
        // Hilt generates test-source code even in modules without tests; don't fail those test tasks.
        tasks.withType<Test>().configureEach { failOnNoDiscoveredTests.set(false) }
        dependencies {
            add("testImplementation", libs.lib("junit4"))
            add("testImplementation", libs.lib("kotlinx-coroutines-test"))
            add("testImplementation", libs.lib("truth"))
        }
    }
}
