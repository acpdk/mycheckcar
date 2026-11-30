import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.util.Properties

@CacheableTask
abstract class GenerateProductTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val properties: RegularFileProperty

    @get:Input
    abstract val packageName: Property<String>

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun generate() {
        val product = Properties().apply { properties.get().asFile.reader().use(::load) }
        fun value(key: String): String = product.getProperty(key)?.trim() ?: throw GradleException("product.properties needs $key")
        val name = value("app.name")
        val letters = value("brand.letters")
        val color = value("brand.color")
        val family = product.getProperty("brand.family")?.trim().orEmpty()
        val community = product.getProperty("community.url")?.trim().orEmpty().removeSuffix("/")
        if (community.isNotEmpty()) url(community)
        val contact = product.getProperty("contact.email")?.trim().orEmpty()
        val patreon = product.getProperty("support.patreon")?.trim().orEmpty()
        if (patreon.isNotEmpty()) url(patreon)
        if (letters.length !in 1..2) throw GradleException("brand.letters must be one or two characters")
        if (!color.matches(Regex("[A-Z][A-Za-z]+"))) throw GradleException("brand.color must name a DkApp entry, such as Notes")
        val directory = output.get().asFile.resolve(packageName.get().replace('.', '/'))
        directory.deleteRecursively()
        directory.mkdirs()
        directory.resolve("ProductConfig.kt").writeText(
            """
            |package ${packageName.get()}
            |
            |import dev.acpdk.core.Legal
            |import dev.acpdk.kit.DkApp
            |import dev.acpdk.kit.DkBrand
            |
            |internal object ProductConfig {
            |    val brand: DkBrand = DkBrand(${quote(name)}, ${quote(letters)}, DkApp.$color.claro, DkApp.$color.oscuro, family = ${if (family.isEmpty()) "null" else quote(family)})
            |    const val COMMUNITY_URL: String = ${quote(community)}
            |    const val CONTACT: String = ${quote(contact)}
            |    const val PATREON: String = ${quote(patreon)}
            |    const val PRIVACY_POLICY_VERSION: String = ${quote(value("privacy.policy.version"))}
            |    val legal: Legal = Legal(${quote(url(value("legal.privacy.url")))}, ${quote(url(value("legal.terms.url")))})
            |}
            |""".trimMargin(),
        )
    }

    private fun url(text: String): String =
        text.takeIf { it.startsWith("https://") } ?: throw GradleException("URLs in product.properties must start with https://")

    private fun quote(text: String): String = "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"").replace("$", "\\$") + "\""
}
