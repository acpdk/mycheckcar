import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

class StrictPlugin : Plugin<Project> {
    override fun apply(project: Project) = with(project) {
        pluginManager.apply("dev.detekt")
        extensions.configure<KotlinMultiplatformExtension> {
            explicitApi()
            compilerOptions { allWarningsAsErrors.set(true) }
        }
        extensions.configure<DetektExtension> {
            buildUponDefaultConfig.set(true)
            allRules.set(false)
            parallel.set(true)
            config.setFrom(rootProject.file("config/detekt.yml"))
            source.setFrom(fileTree("src") { include("**/*.kt") })
        }
        dependencies {
            add("detektPlugins", project(":detekt-rules"))
        }
    }
}
