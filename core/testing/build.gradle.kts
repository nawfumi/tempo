plugins {
    id("tempo.android.library")
}

android {
    namespace = "com.nawfumi.tempo.core.testing"
}

dependencies {
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
}
