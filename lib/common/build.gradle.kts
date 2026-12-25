plugins { alias(libs.plugins.android.library) }
android {
    namespace = "org.fcitx.fcitx5.android.lib.common"
    compileSdk = 36
    buildToolsVersion = "36.0.0"
    defaultConfig { minSdk = 32 }
    buildFeatures { aidl = true }
}
