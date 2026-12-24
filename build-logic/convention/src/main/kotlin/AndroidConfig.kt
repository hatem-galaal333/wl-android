import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project

/** Shared Android settings for app and library modules (spec §2.2: minSdk 29). */
internal fun Project.configureAndroid(extension: CommonExtension) {
    val javaVersion = JavaVersion.toVersion(libs.version("jvmTarget"))
    extension.apply {
        compileSdk = intVersion("compileSdk")
        compileSdkMinor = intVersion("compileSdkMinor") // Compose 2026.12 needs API 37.1+
        defaultConfig.minSdk = intVersion("minSdk")
        compileOptions.sourceCompatibility = javaVersion
        compileOptions.targetCompatibility = javaVersion
        lint.abortOnError = true
        lint.warningsAsErrors = true
        lint.checkDependencies = false
        lint.disable += setOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion", "OldTargetApi")
    }
    configureKotlinCompiler()
    configureQuality()
}

internal fun Project.configureCompose(extension: CommonExtension) {
    pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
    extension.buildFeatures.compose = true
    val bom = libs.lib("compose-bom")
    dependencies.add("implementation", dependencies.platform(bom))
    dependencies.add("implementation", libs.lib("compose-ui"))
    dependencies.add("implementation", libs.lib("compose-material3"))
    dependencies.add("implementation", libs.lib("compose-ui-tooling-preview"))
    dependencies.add("debugImplementation", libs.lib("compose-ui-tooling"))
}

internal fun Project.configureHilt() {
    pluginManager.apply("com.google.devtools.ksp")
    pluginManager.apply("com.google.dagger.hilt.android")
    dependencies.add("implementation", libs.lib("hilt-android"))
    dependencies.add("ksp", libs.lib("hilt-compiler"))
    // Hilt 2.61 ships kotlin-metadata-jvm 2.4, which cannot read Kotlin 2.5 classes. Align it with our Kotlin.
    // Remove once a Hilt release supports Kotlin 2.5 metadata (see docs/adr/ADR-011).
    val kotlinVersion = libs.version("kotlin")
    configurations.configureEach {
        resolutionStrategy.eachDependency {
            if (requested.group == "org.jetbrains.kotlin" && requested.name == "kotlin-metadata-jvm") {
                useVersion(kotlinVersion)
            }
        }
    }
}
