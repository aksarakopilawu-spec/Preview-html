plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val nitikopiKeystorePath = System.getenv("NITIKOPI_KEYSTORE_PATH")
val nitikopiKeystorePassword = System.getenv("NITIKOPI_KEYSTORE_PASSWORD")

// APK release: V1.2, dated 2026-12-22
android {
    namespace = "id.co.nitikopi.croaster"
    compileSdk = 35

    defaultConfig {
        applicationId = "id.co.nitikopi.croaster"
        minSdk = 23
        targetSdk = 28
        versionCode = 3
        versionName = "1.2"
    }

    flavorDimensions += "mode"
    productFlavors {
        create("demo") {
            dimension = "mode"
            applicationIdSuffix = ".demo"
            versionNameSuffix = "-demo"
            buildConfigField("boolean", "DEMO_MODE", "true")
            resValue("string", "app_name", "NitiKopi Demo")
        }
        create("real") {
            dimension = "mode"
            applicationIdSuffix = ".real"
            versionNameSuffix = "-real"
            buildConfigField("boolean", "DEMO_MODE", "false")
            resValue("string", "app_name", "NitiKopi Real")
        }
    }

    signingConfigs {
        create("nitikopiPermanent") {
            storeFile = file(nitikopiKeystorePath ?: "nitikopi-release.jks")
            storePassword = nitikopiKeystorePassword
            keyAlias = "nitikopi"
            keyPassword = nitikopiKeystorePassword
        }
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        debug {
            if (!nitikopiKeystorePath.isNullOrBlank() && !nitikopiKeystorePassword.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("nitikopiPermanent")
            }
        }
        release {
            isMinifyEnabled = false
            if (!nitikopiKeystorePath.isNullOrBlank() && !nitikopiKeystorePassword.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("nitikopiPermanent")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
