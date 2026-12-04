plugins {
    id("tempo.android.library")
}

android {
    namespace = "com.nawfumi.tempo.platform.android"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:common"))
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
