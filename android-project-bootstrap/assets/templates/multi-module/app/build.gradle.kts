import java.util.Properties

plugins {
    alias(libs.plugins.{{PROJECT_SLUG}}.android.application)
    alias(libs.plugins.{{PROJECT_SLUG}}.android.application.compose)
    alias(libs.plugins.{{PROJECT_SLUG}}.hilt)
}

val keystore = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use(::load)
}
val appVersionName: String = providers.gradleProperty("app.versionName").get()

android {
    namespace = "{{PACKAGE}}"

    defaultConfig {
        applicationId = "{{PACKAGE}}"
        versionName = appVersionName
        // MAJOR*10000 + MINOR*100 + PATCH, e.g. 1.2.3 -> 10203
        versionCode = appVersionName.split(".").map(String::toInt).let { (major, minor, patch) ->
            major * 10_000 + minor * 100 + patch
        }
    }

    signingConfigs {
        if (keystore.isNotEmpty()) {
            create("release") {
                storeFile = file(keystore.getProperty("storeFile"))
                storePassword = keystore.getProperty("storePassword")
                keyAlias = keystore.getProperty("keyAlias")
                keyPassword = keystore.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release")
        }
    }

    buildFeatures {
        buildConfig = true
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

dependencies {
    implementation(projects.feature.home)
    implementation(projects.core.designsystem)
    implementation(projects.core.data)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.profileinstaller)
    implementation(libs.timber)
}
