plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.apollo)
}

android {
    namespace = "com.hatch.rickandmorty.network"
    compileSdk = 36

    defaultConfig {
        minSdk = 23
    }
}

apollo {
    service("service") {
        packageName.set("com.hatch.rickandmorty.network")
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    api(libs.apollo.runtime)
}
