import org.gradle.api.DefaultTask
import org.gradle.api.artifacts.Configuration
import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction

abstract class LicenceModulesTask : DefaultTask() {
    @get:Internal
    abstract val configurations: ListProperty<Configuration>

    @get:OutputFile
    abstract val output: RegularFileProperty

    init {
        notCompatibleWithConfigurationCache("resolves the dependency graph of its own project")
        outputs.upToDateWhen { false }
    }

    @TaskAction
    fun write() {
        val modules =
            configurations.get()
                .flatMap { configuration -> configuration.incoming.resolutionResult.allComponents.map { it.id } }
                .filterIsInstance<ModuleComponentIdentifier>()
                .map { "${it.group}:${it.module}:${it.version}" }
                .distinct()
                .sorted()
        output.get().asFile.apply { parentFile.mkdirs() }.writeText(modules.joinToString("\n", postfix = "\n"))
    }
}
