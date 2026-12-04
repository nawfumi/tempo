plugins {
    `kotlin-dsl`
}

group = "com.nawfumi.tempo.buildlogic"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

dependencies {
    compileOnly(libs.android.gradle.plugin)
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.compose.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("androidLibrary") {
            id = "tempo.android.library"
            implementationClass = "com.nawfumi.tempo.buildlogic.AndroidLibraryConventionPlugin"
        }
        register("androidLibraryCompose") {
            id = "tempo.android.library.compose"
            implementationClass = "com.nawfumi.tempo.buildlogic.AndroidLibraryComposeConventionPlugin"
        }
    }
}
