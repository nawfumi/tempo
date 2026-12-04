plugins {
    id("tempo.android.library")
}

android {
    namespace = "com.nawfumi.tempo.core.domain"
}

dependencies {
    api(project(":core:model"))
    api(project(":core:common"))

    implementation(libs.javax.inject)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(project(":core:testing"))
}
