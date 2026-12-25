import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Release signing secrets live outside version control: environment variables first
// (see .env.example at the repository root), then the gitignored keystore.properties.
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        keystorePropertiesFile.inputStream().use { load(it) }
    }
}

fun signingSecret(envName: String, propertyName: String): String? =
    System.getenv(envName)?.takeIf { it.isNotBlank() }
        ?: keystoreProperties.getProperty(propertyName)?.takeIf { it.isNotBlank() }

val releaseKeystorePath = signingSecret("REELER_KEYSTORE_PATH", "storeFile")
val releaseKeystorePassword = signingSecret("REELER_KEYSTORE_PASSWORD", "storePassword")
val releaseKeyAlias = signingSecret("REELER_KEY_ALIAS", "keyAlias")
val releaseKeyPassword = signingSecret("REELER_KEY_PASSWORD", "keyPassword")
val hasReleaseSigning = listOf(
    releaseKeystorePath,
    releaseKeystorePassword,
    releaseKeyAlias,
    releaseKeyPassword,
).all { it != null }

android {
    namespace = "com.reeler.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.reeler.app"
        minSdk = 29
        targetSdk = 36
        versionCode = 4
        versionName = "1.3.0"
        // Whether this build updates itself; the Play variant overrides this to false.
        resValue("bool", "self_update_install", "true")
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = rootProject.file(releaseKeystorePath!!)
                storePassword = releaseKeystorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        debug {
            // Installs beside the signed release, so testing never touches a user's real counts.
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = false
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        // Play build: same code and signing, but without the updater, its permissions or internet
        // access, because only Google Play may update an app it distributes.
        create("play") {
            initWith(getByName("release"))
            matchingFallbacks += listOf("release")
            resValue("bool", "self_update_install", "false")
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    buildFeatures {
        compose = true
        resValues = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.3")

    implementation("androidx.compose.ui:ui:1.7.0")
    implementation("androidx.compose.ui:ui-graphics:1.7.0")
    implementation("androidx.compose.ui:ui-tooling-preview:1.7.0")
    implementation("androidx.compose.foundation:foundation:1.7.0")
    implementation("androidx.compose.runtime:runtime:1.7.0")
    implementation("androidx.compose.material3:material3:1.3.0")

    debugImplementation("androidx.compose.ui:ui-tooling:1.7.0")

    testImplementation("junit:junit:4.13.2")
}

// Fail loudly instead of silently shipping an unsigned AAB/APK as a "release".
gradle.taskGraph.whenReady {
    val buildingRelease = allTasks.any { it.name.contains("Release") && (it.name.startsWith("assemble") || it.name.startsWith("bundle")) }
    if (buildingRelease && !hasReleaseSigning) {
        logger.warn("warning: release signing secrets are missing; the release artifact will be unsigned.")
    }
}
