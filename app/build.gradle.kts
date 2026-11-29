import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    id("boilerplate.multiplatform")
    id("boilerplate.strict")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.sqldelight)
    alias(libs.plugins.roborazzi)
}

val generateProduct =
    tasks.register<GenerateProductTask>("generateProduct") {
        properties.set(rootProject.layout.projectDirectory.file("product.properties"))
        packageName.set("com.acpdk.mycheckcar")
        output.set(layout.buildDirectory.dir("generated/product"))
    }

kotlin {
    targets.withType<KotlinNativeTarget>().configureEach {
        binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }
    sourceSets {
        commonMain {
            kotlin.srcDir(generateProduct)
        }
        commonMain.dependencies {
            implementation(projects.core)
            implementation(libs.sqldelight.coroutines)
            implementation(libs.navigationevent.compose)
        }
        androidMain.dependencies {
            implementation(libs.sqldelight.android)
        }
        iosMain.dependencies {
            implementation(libs.sqldelight.native)
        }
        jvmTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.sqldelight.jvm)
            implementation(libs.coroutines.test)
            implementation(libs.compose.ui.test)
            implementation(compose.desktop.currentOs)
            implementation(libs.roborazzi.compose.desktop)
        }
    }
}

sqldelight {
    databases {
        create("AppDatabase") {
            packageName.set("com.acpdk.mycheckcar")
        }
    }
}

roborazzi {
    outputDir.set(file("screenshots"))
}

tasks.register<JavaExec>("brand") {
    group = "product"
    description = "Regenerates the app icons, launch colors and store images from product.properties"
    val test = kotlin.jvm().compilations.getByName("test")
    classpath = files(test.output.allOutputs, test.runtimeDependencyFiles)
    mainClass.set("com.acpdk.mycheckcar.brand.BrandAssetsKt")
    args(rootProject.layout.projectDirectory.asFile.absolutePath)
}

val androidLicenceModules =
    project(":androidApp").tasks.register<LicenceModulesTask>("licenceModules") {
        val android = project
        this.configurations.add(provider { android.configurations.getByName("releaseRuntimeClasspath") })
        output.set(android.layout.buildDirectory.file("licences/modules.txt"))
    }

tasks.register<LicencesTask>("licences") {
    group = "product"
    description = "Writes the open-source licences of every Android and iOS dependency into the app"
    moduleLists.from(androidLicenceModules)
    this.configurations.add(provider { project.configurations.getByName("iosArm64CompileKlibraries") })
    val appPackage = "com.acpdk.mycheckcar"
    packageName.set(appPackage)
    output.set(layout.projectDirectory.file("src/commonMain/kotlin/${appPackage.replace('.', '/')}/Licences.kt"))
}

tasks.withType<Test>().configureEach {
    systemProperty("user.language", "en")
    systemProperty("user.country", "IE")
    systemProperty("user.timezone", "UTC")
}
