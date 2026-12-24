plugins {
    alias(libs.plugins.wl.android.library)
}

android {
    namespace = "com.hatemgalaal.walletledger.core.database"
}

dependencies {
    implementation(project(":core:domain"))
}
