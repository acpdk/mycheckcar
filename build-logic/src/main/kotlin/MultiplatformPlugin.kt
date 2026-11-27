import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

class MultiplatformPlugin : Plugin<Project> {
    override fun apply(project: Project) = with(project) {
        pluginManager.apply("org.jetbrains.kotlin.multiplatform")
        pluginManager.apply("com.android.kotlin.multiplatform.library")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        pluginManager.apply("org.jetbrains.compose")
        val versions = extensions.getByType<VersionCatalogsExtension>().named("libs")
        fun version(name: String) = versions.findVersion(name).get().requiredVersion.toInt()
        extensions.configure<KotlinMultiplatformExtension> {
            jvmToolchain(JAVA_VERSION)
            extensions.configure<KotlinMultiplatformAndroidLibraryTarget>("android") {
                namespace = "dev.acpdk." + project.name.replace("-", ".")
                compileSdk = version("android-compileSdk")
                minSdk = version("android-minSdk")
                compilerOptions { jvmTarget.set(JvmTarget.JVM_21) }
                androidResources { enable = true }
            }
            iosArm64()
            iosSimulatorArm64()
            jvm()
            compilerOptions { freeCompilerArgs.add("-Xexpect-actual-classes") }
        }
    }

    private companion object {
        const val JAVA_VERSION = 21
    }
}
