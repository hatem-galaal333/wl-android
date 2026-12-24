plugins {
    alias(libs.plugins.wl.android.feature)
}

android {
    namespace = "com.hatemgalaal.walletledger.feature.samples"
}

dependencies {
    implementation(libs.androidx.core.ktx)
}
