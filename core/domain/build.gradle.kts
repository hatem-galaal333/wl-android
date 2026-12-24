plugins {
    alias(libs.plugins.wl.jvm.library)
}

dependencies {
    // Flow in repository interfaces; pure Kotlin, no Android.
    api(libs.kotlinx.coroutines.core)
}
