import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val localProps = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) load(file.inputStream())
}

android {
    namespace = "com.prismcrew.prismPortal"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.prismcrew.prismPortal"
        minSdk = 26
        targetSdk = 34
        versionCode = 11
        versionName = "2.0.2"
    }

    signingConfigs {
        create("release") {
            val storePath = localProps.getProperty("PRISM_STORE_FILE") ?: ""
            if (storePath.isNotEmpty()) {
                storeFile = file(storePath)
                storePassword = localProps.getProperty("PRISM_STORE_PASSWORD") ?: ""
                keyAlias = localProps.getProperty("PRISM_KEY_ALIAS") ?: ""
                keyPassword = localProps.getProperty("PRISM_KEY_PASSWORD") ?: ""
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.10"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation(platform("androidx.compose:compose-bom:2024.02.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.work:work-runtime-ktx:2.9.0")
}
