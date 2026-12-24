plugins {
    id("wl.android.application")
}

// Display name is injected at build time (AC-5): Gradle property `appName`, then env APP_NAME, else "WL".
val displayName: String = (findProperty("appName") as String?)
    ?: providers.environmentVariable("APP_NAME").orNull
    ?: "WL"
val semVer: String = property("wl.versionName") as String

/** versionCode = MAJOR*10000 + MINOR*100 + PATCH (so 1.2.3 -> 10203). */
fun versionCodeOf(version: String): Int {
    val (major, minor, patch) = version.split(".").map(String::toInt)
    return major * 10_000 + minor * 100 + patch
}

android {
    namespace = "com.hatemgalaal.walletledger"
    defaultConfig {
        applicationId = "com.hatemgalaal.walletledger"
        versionName = semVer
        versionCode = versionCodeOf(semVer)
        resValue("string", "app_name", displayName)
    }
    buildFeatures.buildConfig = true
    buildFeatures.resValues = true

    // Signing values come only from CI secrets (env vars); nothing secret lives in the repo.
    val keystorePath = providers.environmentVariable("KEYSTORE_FILE").orNull
    signingConfigs {
        if (keystorePath != null) {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = providers.environmentVariable("KEYSTORE_PASSWORD").get()
                keyAlias = providers.environmentVariable("KEY_ALIAS").get()
                keyPassword = providers.environmentVariable("KEY_PASSWORD").get()
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (keystorePath != null) signingConfig = signingConfigs.getByName("release")
        }
        // Same code and optimisation as release, signed with the debug key: used to measure
        // what a customer gets (startup, smoothness) on test devices. Never published.
        create("benchmark") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
            applicationIdSuffix = ".benchmark"
        }
    }
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:ui"))
    implementation(project(":feature:dashboard"))
    implementation(project(":feature:transactions"))
    implementation(project(":feature:wallets"))
    implementation(project(":feature:reports"))
    implementation(project(":feature:settings"))
    implementation(project(":feature:samples"))
    implementation(project(":feature:onboarding"))
    // Core modules the Hilt graph needs at runtime (capture, encrypted storage, key).
    implementation(project(":core:capture"))
    implementation(project(":core:database"))
    implementation(project(":core:security"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.timber)
}
