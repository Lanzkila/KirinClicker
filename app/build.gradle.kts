plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val preReleaseBuildNumber =
    providers.environmentVariable("GITHUB_RUN_NUMBER").orNull?.toIntOrNull() ?: 1
val isPreReleaseBuild =
    gradle.startParameter.taskNames.any { it.contains("prerelease", ignoreCase = true) }

android {
    namespace = "com.kirin.clicker"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.kirin.clicker"
        minSdk = 26
        targetSdk = 35
        versionCode = if (isPreReleaseBuild) {
            currentVersion.preReleaseCode + preReleaseBuildNumber
        } else {
            currentVersion.code
        }
        versionName = currentVersion.name
    }

    buildFeatures { compose = true }

    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("debug")
        }
        create("prerelease") {
            initWith(getByName("release"))
            applicationIdSuffix = ".prerelease"
            versionNameSuffix = "-pre.$preReleaseBuildNumber"
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.core:core-ktx:1.15.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
