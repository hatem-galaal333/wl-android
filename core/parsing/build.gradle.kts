plugins {
    alias(libs.plugins.wl.jvm.library)
}

dependencies {
    implementation(project(":core:domain"))
}
