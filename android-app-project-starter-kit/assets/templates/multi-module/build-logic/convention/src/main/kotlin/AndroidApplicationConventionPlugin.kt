import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import {{PACKAGE}}.buildlogic.configureAndroidApplication

/** `{{PROJECT_SLUG}}.android.application`: AGP application with shared SDK levels and Java/Kotlin targets. */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.application")
        extensions.configure<ApplicationExtension> { configureAndroidApplication(this) }
    }
}
