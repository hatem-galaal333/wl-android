plugins {
    alias(libs.plugins.wl.android.library)
}

android {
    namespace = "com.hatemgalaal.walletledger.core.capture"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:parsing"))
}
