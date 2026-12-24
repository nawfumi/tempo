plugins {
    id("tempo.android.library.compose")
}

android {
    namespace = "com.nawfumi.tempo.core.ui"
}

dependencies {
    implementation(project(":core:designsystem"))

    api(libs.kotlinx.datetime)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)

    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
}
