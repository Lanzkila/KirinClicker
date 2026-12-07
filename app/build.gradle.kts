plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val preReleaseBuildNumber =
    providers.environmentVariable("GITHUB_RUN_NUMBER").orNull?.toIntOrNull() ?: 1
val isPreReleaseBuild =
    gradle.startParameter.taskNames.any { it.contains("prerelease", ignoreCase = true) }

val releaseStoreFile = providers.environmentVariable("KIRIN_RELEASE_STORE_FILE").orNull
val releaseStorePassword = providers.environmentVariable("KIRIN_RELEASE_STORE_PASSWORD").orNull
val releaseKeyAlias = providers.environmentVariable("KIRIN_RELEASE_KEY_ALIAS").orNull
val releaseKeyPassword = providers.environmentVariable("KIRIN_RELEASE_KEY_PASSWORD").orNull
val hasReleaseSigning = listOf(
    releaseStoreFile,
    releaseStorePassword,
    releaseKeyAlias,
    releaseKeyPassword
).all { !it.isNullOrBlank() }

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

    signingConfigs {
        if (hasReleaseSigning) {
            create("production") {
                storeFile = file(releaseStoreFile!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    buildTypes {
        getByName("release") {
            signingConfig = if (hasReleaseSigning) {
                signingConfigs.getByName("production")
            } else {
                logger.warn(
                    "KirinClicker: production keystore not configured; using debug signing. " +
                        "Set KIRIN_RELEASE_STORE_FILE, KIRIN_RELEASE_STORE_PASSWORD, " +
                        "KIRIN_RELEASE_KEY_ALIAS, and KIRIN_RELEASE_KEY_PASSWORD for production builds."
                )
                signingConfigs.getByName("debug")
            }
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
    testImplementation("junit:junit:4.13.2")
}
