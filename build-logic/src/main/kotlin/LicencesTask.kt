import org.gradle.api.DefaultTask
import org.gradle.api.artifacts.Configuration
import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.gradle.api.artifacts.result.ResolvedArtifactResult
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import org.gradle.maven.MavenModule
import org.gradle.maven.MavenPomArtifact
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

abstract class LicencesTask : DefaultTask() {
    @get:Internal
    abstract val configurations: ListProperty<Configuration>

    @get:InputFiles
    abstract val moduleLists: ConfigurableFileCollection

    @get:Input
    abstract val packageName: Property<String>

    @get:OutputFile
    abstract val output: RegularFileProperty

    init {
        notCompatibleWithConfigurationCache("resolves the POM files of every dependency")
    }

    private data class Module(val group: String, val module: String, val version: String)

    private class Entry(val group: String, val name: String, val version: String, val licence: String, val url: String)

    @TaskAction
    fun generate() {
        val resolved =
            configurations.get()
                .flatMap { configuration -> configuration.incoming.resolutionResult.allComponents.map { it.id } }
                .filterIsInstance<ModuleComponentIdentifier>()
                .map { Module(it.group, it.module, it.version) }
        val listed =
            moduleLists.files.flatMap { file -> file.readLines().filter(String::isNotBlank) }
                .map { line -> line.split(':').let { Module(it[0], it[1], it[2]) } }
        val modules = (listed + resolved).distinctBy { "${it.group}:${it.module}" }
        val poms = poms(modules)
        val entries =
            modules.map { module ->
                val (licence, url) = licence(poms, "${module.group}:${module.module}:${module.version}") ?: ("" to "")
                Entry(module.group, module.module, module.version, licence, url)
            }.sortedWith(compareBy({ it.group }, { it.name }))
        val missing = entries.filter { it.licence.isEmpty() }.map { "${it.group}:${it.name}" }
        if (missing.isNotEmpty()) logger.warn("No licence found in the POM of: ${missing.joinToString()}")
        output.get().asFile.apply { parentFile.mkdirs() }.writeText(source(entries))
    }

    private fun poms(modules: List<Module>): MutableMap<String, File> {
        val found = mutableMapOf<String, File>()
        val query = project.dependencies.createArtifactResolutionQuery()
        modules.forEach { query.forModule(it.group, it.module, it.version) }
        query
            .withArtifacts(MavenModule::class.java, MavenPomArtifact::class.java)
            .execute()
            .resolvedComponents
            .forEach { component ->
                val id = component.id as ModuleComponentIdentifier
                component.getArtifacts(MavenPomArtifact::class.java).filterIsInstance<ResolvedArtifactResult>().firstOrNull()?.let {
                    found["${id.group}:${id.module}:${id.version}"] = it.file
                }
            }
        var parents = found.values.mapNotNull(::parent).distinct().filterNot { it in found }
        while (parents.isNotEmpty()) {
            parents.forEach { coordinate ->
                val pom = project.dependencies.create("$coordinate@pom")
                runCatching { project.configurations.detachedConfiguration(pom).apply { isTransitive = false }.singleFile }
                    .onSuccess { found[coordinate] = it }
                    .onFailure { logger.warn("Could not resolve the parent POM $coordinate") }
            }
            parents = parents.mapNotNull { found[it] }.mapNotNull(::parent).distinct().filterNot { it in found }
        }
        return found
    }

    private fun licence(poms: Map<String, File>, coordinate: String): Pair<String, String>? {
        val file = poms[coordinate] ?: return null
        val root = parse(file)
        val licence = (root.getElementsByTagName("licenses").item(0) as Element?)?.getElementsByTagName("license")?.item(0) as Element?
        if (licence != null) return text(licence, "name") to text(licence, "url")
        return parent(file)?.let { licence(poms, it) }
    }

    private fun parent(file: File): String? {
        val parent = parse(file).getElementsByTagName("parent").item(0) as Element? ?: return null
        return "${text(parent, "groupId")}:${text(parent, "artifactId")}:${text(parent, "version")}"
    }

    private fun parse(file: File): Element =
        DocumentBuilderFactory.newInstance().apply {
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            isExpandEntityReferences = false
        }.newDocumentBuilder().parse(file).documentElement

    private fun text(element: Element, tag: String): String =
        element.getElementsByTagName(tag).item(0)?.textContent?.trim().orEmpty()

    private fun source(entries: List<Entry>): String =
        buildString {
            appendLine("package ${packageName.get()}")
            appendLine()
            appendLine("import dev.acpdk.core.Licence")
            appendLine()
            appendLine("internal val LICENCES: List<Licence> =")
            appendLine("    listOf(")
            entries.forEach { entry ->
                appendLine("        Licence(")
                appendLine("            ${quote("${entry.group}:${entry.name}")},")
                appendLine("            ${quote(entry.version)},")
                appendLine("            ${quote(entry.licence)},")
                appendLine("            ${quote(entry.url)},")
                appendLine("        ),")
            }
            appendLine("    )")
        }

    private fun quote(text: String): String = "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"").replace("$", "\\$") + "\""
}
