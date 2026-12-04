package {{PACKAGE}}.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

val JAVA_VERSION = JavaVersion.VERSION_17
val JVM_TARGET = JvmTarget.JVM_17

/** `app.compileSdk` from gradle.properties, which may carry a minor API level: "37.1" -> (37, 1). */
internal fun Project.compileSdkLevel(): Pair<Int, Int> {
    val parts = providers.gradleProperty("app.compileSdk").get().split(".")
    return parts[0].toInt() to (parts.getOrNull(1)?.toInt() ?: 0)
}

/** Shared settings for the :app module. */
internal fun Project.configureAndroidApplication(extension: ApplicationExtension) = extension.apply {
    val (major, minor) = compileSdkLevel()
    compileSdk { version = release(major) { minorApiLevel = minor } }
    defaultConfig {
        minSdk = intProperty("app.minSdk")
        targetSdk = intProperty("app.targetSdk")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JAVA_VERSION
        targetCompatibility = JAVA_VERSION
    }
    testOptions.unitTests.isIncludeAndroidResources = true
    configureKotlinJvmTarget()
}

/** Shared settings for every Android library module. */
internal fun Project.configureAndroidLibrary(extension: LibraryExtension) = extension.apply {
    val (major, minor) = compileSdkLevel()
    compileSdk { version = release(major) { minorApiLevel = minor } }
    defaultConfig {
        minSdk = intProperty("app.minSdk")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JAVA_VERSION
        targetCompatibility = JAVA_VERSION
    }
    testOptions.unitTests.isIncludeAndroidResources = true
    configureKotlinJvmTarget()
}

/** Shared settings for pure Kotlin/JVM modules. */
internal fun Project.configureKotlinJvm() {
    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = JAVA_VERSION
        targetCompatibility = JAVA_VERSION
    }
    configureKotlinJvmTarget()
}

internal fun Project.configureKotlinJvmTarget() {
    tasks.withType<KotlinJvmCompile>().configureEach {
        compilerOptions.jvmTarget.set(JVM_TARGET)
    }
}
