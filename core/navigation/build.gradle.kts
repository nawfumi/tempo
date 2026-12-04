plugins {
    id("tempo.android.library")
}

android {
    namespace = "com.nawfumi.tempo.core.navigation"
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))

    api(libs.androidx.annotation)
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.material.icons.core)

    testImplementation(libs.junit)
}
