plugins {
    id("boilerplate.multiplatform")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.compose.runtime)
            api(libs.compose.foundation)
            api(libs.compose.ui)
            api(libs.compose.material3)
            api(libs.compose.resources)
            api(libs.compose.ui.backhandler)
        }
    }
}

compose.resources {
    publicResClass = false
    packageOfResClass = "dev.acpdk.kit.recursos"
}
