import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import {{PACKAGE}}.buildlogic.configureCompose

/** `{{PROJECT_SLUG}}.android.library.compose`: Compose for a library module. */
class AndroidLibraryComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.library")
        extensions.configure<LibraryExtension> { buildFeatures.compose = true }
        configureCompose()
    }
}
