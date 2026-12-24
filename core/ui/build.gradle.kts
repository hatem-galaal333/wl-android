plugins {
    alias(libs.plugins.wl.android.library)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.hatemgalaal.walletledger.core.ui"
    buildFeatures { compose = true }
}

dependencies {
    implementation(platform(libs.compose.bom))
    api(libs.compose.ui)
    api(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    debugImplementation(libs.compose.ui.tooling)
}
