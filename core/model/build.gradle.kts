plugins {
    id("tempo.android.library")
}

android {
    namespace = "com.nawfumi.tempo.core.model"
}

dependencies {
    api(libs.kotlinx.datetime)

    testImplementation(libs.junit)
}
