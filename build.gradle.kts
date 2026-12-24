// Puts the plugins on the build classpath once; modules apply them through build-logic conventions.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.room) apply false
}

// `./gradlew check` also runs the build-logic tests (module rule tests).
tasks.register("check") {
    group = "verification"
    description = "Runs all checks of all modules and the build-logic tests."
    dependsOn(gradle.includedBuild("build-logic").task(":convention:test"))
    dependsOn(subprojects.filter { it.buildFile.exists() }.map { "${it.path}:check" })
}
