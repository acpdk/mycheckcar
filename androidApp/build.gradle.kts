import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

val product = Properties().apply { rootProject.file("product.properties").reader().use(::load) }

android {
    buildFeatures { resValues = true }
    namespace = "com.example.app.android"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    defaultConfig {
        applicationId = product.getProperty("app.id")
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = product.getProperty("app.version.code").toInt()
        versionName = product.getProperty("app.version.name")
        resValue("string", "app_name", product.getProperty("app.name"))
        resValue("string", "app_links_host", product.getProperty("app.links.host"))
        resValue("string", "google_cloud_project_number", product.getProperty("google.cloud.project.number"))
        resValue("string", "firebase_application_id", product.getProperty("firebase.application.id"))
        resValue("string", "firebase_api_key", product.getProperty("firebase.api.key"))
        resValue("string", "firebase_project_id", product.getProperty("firebase.project.id"))
        manifestPlaceholders["appLinksHost"] = product.getProperty("app.links.host")
    }
    buildTypes {
        debug {
            resValue("string", "backend_origin", product.getProperty("backend.origin.debug"))
        }
        release {
            resValue("string", "backend_origin", product.getProperty("backend.origin"))
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    packaging {
        resources.excludes += setOf("META-INF/*.version", "META-INF/**/LICENSE*", "DebugProbesKt.bin", "kotlin-tooling-metadata.json")
    }
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

kotlin {
    jvmToolchain(21)
    compilerOptions { allWarningsAsErrors.set(true) }
}

dependencies {
    implementation(projects.app)
    implementation(libs.activity.compose)
}
