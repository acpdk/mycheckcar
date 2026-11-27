plugins {
    id("boilerplate.multiplatform")
    id("boilerplate.strict")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core)
            api(libs.ktor.client.core)
            api(libs.serialization.json)
        }
        androidMain.dependencies {
            api(libs.ktor.client.okhttp)
        }
        jvmMain.dependencies {
            api(libs.ktor.client.okhttp)
        }
        iosMain.dependencies {
            api(libs.ktor.client.darwin)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.coroutines.test)
            implementation(libs.ktor.client.mock)
        }
    }
}
