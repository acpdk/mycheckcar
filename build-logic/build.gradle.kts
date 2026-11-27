plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(libs.plugin.kotlin)
    implementation(libs.plugin.compose.compiler)
    implementation(libs.plugin.compose)
    implementation(libs.plugin.android)
    implementation(libs.plugin.detekt)
}

gradlePlugin {
    plugins {
        register("multiplatform") {
            id = "boilerplate.multiplatform"
            implementationClass = "MultiplatformPlugin"
        }
        register("strict") {
            id = "boilerplate.strict"
            implementationClass = "StrictPlugin"
        }
    }
}
