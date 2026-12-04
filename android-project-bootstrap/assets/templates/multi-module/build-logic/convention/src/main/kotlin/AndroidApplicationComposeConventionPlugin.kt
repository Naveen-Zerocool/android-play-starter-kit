import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import {{PACKAGE}}.buildlogic.configureCompose

/** `{{PROJECT_SLUG}}.android.application.compose`: Compose for the app module. */
class AndroidApplicationComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.application")
        extensions.configure<ApplicationExtension> { buildFeatures.compose = true }
        configureCompose()
    }
}
