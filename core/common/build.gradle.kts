plugins {
    id("tempo.android.library")
}

android {
    namespace = "com.nawfumi.tempo.core.common"
}

dependencies {
    api(libs.kotlinx.coroutines.core)
    api(libs.kotlinx.datetime)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
