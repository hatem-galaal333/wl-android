plugins {
    alias(libs.plugins.wl.android.library)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.hatemgalaal.walletledger.core.security"
}

dependencies {
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
}
