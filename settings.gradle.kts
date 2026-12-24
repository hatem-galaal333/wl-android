pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "wl-android"

// App shell
include(":app")

// Core modules (spec §6.1)
include(
    ":core:domain",
    ":core:parsing",
    ":core:database",
    ":core:capture",
    ":core:reports",
    ":core:email",
    ":core:security",
    ":core:ui",
)

// Feature modules: one per area, never depending on each other
include(
    ":feature:onboarding",
    ":feature:dashboard",
    ":feature:transactions",
    ":feature:wallets",
    ":feature:tasks",
    ":feature:review",
    ":feature:counterparties",
    ":feature:reports",
    ":feature:email",
    ":feature:settings",
    ":feature:backup",
    ":feature:lock",
    ":feature:samples",
)
