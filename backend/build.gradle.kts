plugins {
    id("boilerplate.multiplatform")
    id("boilerplate.strict")
    alias(libs.plugins.kotlin.serialization)
}

val generateApi =
    tasks.register<GenerateApiTask>("generateApi") {
        spec.set(rootProject.layout.projectDirectory.file("openapi.json"))
        packageName.set("dev.acpdk.backend.api")
        prefix.set("/api/v1")
        output.set(layout.buildDirectory.dir("generated/api"))
    }

kotlin {
    sourceSets {
        commonMain {
            kotlin.srcDir(generateApi)
            dependencies {
                api(projects.net)
                implementation(libs.navigationevent.compose)
            }
        }
        androidMain.dependencies {
            implementation(libs.credentials)
            implementation(libs.credentials.play.services)
            implementation(libs.browser)
            implementation(libs.integrity)
            implementation(libs.firebase.messaging)
        }
        jvmTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.coroutines.test)
            implementation(libs.ktor.client.mock)
        }
    }
}
