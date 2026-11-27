plugins {
    id("boilerplate.multiplatform")
    id("boilerplate.strict")
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.dk)
            api(libs.navigation.compose)
            api(libs.lifecycle.viewmodel.compose)
            api(libs.coroutines.core)
            api(libs.serialization.core)
            implementation(libs.datastore.preferences.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        jvmTest.dependencies {
            implementation(libs.coroutines.test)
            implementation(libs.compose.ui.test)
            implementation(compose.desktop.currentOs)
        }
    }
}
