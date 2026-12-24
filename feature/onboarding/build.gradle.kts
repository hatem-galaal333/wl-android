plugins {
    alias(libs.plugins.wl.android.feature)
}

android {
    namespace = "com.hatemgalaal.walletledger.feature.onboarding"
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    testImplementation(libs.junit4)
    testImplementation(libs.kotlin.test)
}
