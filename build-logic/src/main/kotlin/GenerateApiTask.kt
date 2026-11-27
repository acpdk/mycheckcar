import groovy.json.JsonSlurper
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

@CacheableTask
abstract class GenerateApiTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val spec: RegularFileProperty

    @get:Input
    abstract val packageName: Property<String>

    @get:Input
    abstract val prefix: Property<String>

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun generate() {
        @Suppress("UNCHECKED_CAST")
        val document = JsonSlurper().parse(spec.get().asFile) as Map<String, Any?>
        val generator = ApiGenerator(document, packageName.get(), prefix.get())
        val directory = output.get().asFile.resolve(packageName.get().replace('.', '/'))
        directory.deleteRecursively()
        directory.mkdirs()
        directory.resolve("Models.kt").writeText(generator.models())
        directory.resolve("Api.kt").writeText(generator.operations())
    }
}

@Suppress("UNCHECKED_CAST")
private class ApiGenerator(document: Map<String, Any?>, private val packageName: String, private val prefix: String) {
    private val schemas = ((document["components"] as Map<String, Any?>?)?.get("schemas") as Map<String, Any?>?).orEmpty()
    private val paths = (document["paths"] as Map<String, Any?>?).orEmpty()

    fun models(): String =
        buildString {
            appendLine("package $packageName")
            appendLine()
            appendLine("import kotlinx.serialization.SerialName")
            appendLine("import kotlinx.serialization.Serializable")
            appendLine("import kotlinx.serialization.json.JsonObject")
            schemas.toSortedMap().forEach { (name, schema) ->
                appendLine()
                append(model(name, schema as Map<String, Any?>))
            }
        }

    private fun model(name: String, schema: Map<String, Any?>): String {
        if (schema["type"] != "object") fail("schema $name is not an object")
        val properties = (schema["properties"] as Map<String, Any?>?).orEmpty().toSortedMap()
        val required = (schema["required"] as List<String>?).orEmpty().toSet()
        if (properties.isEmpty()) return "public typealias $name = JsonObject\n"
        return buildString {
            appendLine("@Serializable")
            appendLine("public data class $name(")
            properties.forEach { (wire, property) ->
                val type = type(property as Map<String, Any?>, "$name.$wire")
                val optional = wire !in required
                val kotlinType = if (optional && !type.endsWith("?")) "$type?" else type
                val default = if (kotlinType.endsWith("?")) " = null" else ""
                val field = camel(wire)
                val annotation = if (field != wire) "@SerialName(\"$wire\") " else ""
                appendLine("    ${annotation}public val ${escape(field)}: $kotlinType$default,")
            }
            appendLine(")")
        }
    }

    private fun type(schema: Map<String, Any?>, where: String): String {
        (schema["\$ref"] as String?)?.let { return it.substringAfterLast('/') }
        val declared = schema["type"]
        val (kind, nullable) =
            when (declared) {
                is String -> declared to false
                is List<*> -> (declared.filterNot { it == "null" }.singleOrNull() as String? ?: fail("$where has type $declared")) to ("null" in declared)
                null -> if (schema.isEmpty() || schema.keys == setOf("description")) "any" to false else fail("$where has no type")
                else -> fail("$where has type $declared")
            }
        unsupported.firstOrNull { it in schema }?.let { fail("$where uses $it") }
        val base =
            when (kind) {
                "string" -> "String"
                "boolean" -> "Boolean"
                "integer" -> if (schema["format"] == "int32") "Int" else "Long"
                "number" -> "Double"
                "array" -> "List<${type(schema["items"] as Map<String, Any?>? ?: fail("$where has no items"), "$where[]")}>"
                "object" -> objectType(schema, where)
                "any" -> "kotlinx.serialization.json.JsonElement"
                else -> fail("$where has type $kind")
            }
        return if (nullable) "$base?" else base
    }

    private fun objectType(schema: Map<String, Any?>, where: String): String {
        val values = schema["additionalProperties"]
        return if (values is Map<*, *> && values.isNotEmpty() && schema["properties"] == null) {
            "Map<String, ${type(values as Map<String, Any?>, "$where{}")}>"
        } else {
            "JsonObject"
        }
    }

    fun operations(): String =
        buildString {
            appendLine("package $packageName")
            appendLine()
            appendLine("import dev.acpdk.net.ApiTransport")
            appendLine("import kotlinx.serialization.builtins.ListSerializer")
            appendLine("import kotlinx.serialization.builtins.MapSerializer")
            appendLine("import kotlinx.serialization.builtins.serializer")
            appendLine("import kotlinx.serialization.json.JsonObject")
            appendLine()
            appendLine("public class Api(private val transport: ApiTransport) {")
            paths.toSortedMap().forEach { (path, item) ->
                (item as Map<String, Any?>).toSortedMap().forEach { (method, operation) ->
                    if (method in METHODS && !redirectOnly(operation as Map<String, Any?>)) append(operation(path, method, operation))
                }
            }
            appendLine("}")
        }

    private fun redirectOnly(operation: Map<String, Any?>): Boolean {
        val codes = (operation["responses"] as Map<String, Any?>?).orEmpty().keys
        return codes.none { it.startsWith("2") } && codes.any { it.startsWith("3") }
    }

    private fun operation(path: String, method: String, operation: Map<String, Any?>): String {
        val where = "${method.uppercase()} $path"
        val parameters = (operation["parameters"] as List<Map<String, Any?>>?).orEmpty()
        val pathParameters = parameters.filter { it["in"] == "path" }.map { it["name"] as String }
        val queryParameters = parameters.filter { it["in"] == "query" }
        val body = requestBody(operation, where)
        val response = response(operation, where)
        val arguments =
            buildList {
                pathParameters.forEach { add("${escape(camel(it))}: String") }
                body?.let { add("body: ${it.first}") }
                queryParameters.forEach {
                    val name = it["name"] as String
                    add("${escape(camel(name))}: String? = null")
                }
            }
        val name = method + path.removePrefix(prefix).split('/').filter { it.isNotEmpty() }.joinToString("") { segment ->
            if (segment.startsWith("{")) "By" + capital(camel(segment.trim('{', '}'))) else capital(camel(segment))
        }
        val pathMap = if (pathParameters.isEmpty()) "emptyMap()" else "mapOf(" + pathParameters.joinToString { "\"$it\" to ${escape(camel(it))}" } + ")"
        val queryMap =
            if (queryParameters.isEmpty()) "emptyMap()" else "mapOf(" + queryParameters.joinToString { "\"${it["name"]}\" to ${escape(camel(it["name"] as String))}" } + ")"
        val encoded = body?.let { "transport.encode(${it.second}, body)" } ?: "null"
        return buildString {
            appendLine()
            appendLine("    public suspend fun $name(${arguments.joinToString()}): ${response.first} =")
            appendLine("        transport.send(\"${method.uppercase()}\", \"$path\", $pathMap, $queryMap, $encoded, ${response.second})")
        }
    }

    private fun requestBody(operation: Map<String, Any?>, where: String): Pair<String, String>? {
        val content = ((operation["requestBody"] as Map<String, Any?>?)?.get("content") as Map<String, Any?>?) ?: return null
        val schema = ((content["application/json"] as Map<String, Any?>?)?.get("schema") as Map<String, Any?>?) ?: fail("$where body is not JSON")
        val type = type(schema, "$where body")
        return type to serializer(type)
    }

    private fun response(operation: Map<String, Any?>, where: String): Pair<String, String> {
        val responses = (operation["responses"] as Map<String, Any?>?).orEmpty()
        val success = responses.entries.firstOrNull { it.key.startsWith("2") }?.value as Map<String, Any?>? ?: fail("$where has no success response")
        val schema = ((success["content"] as Map<String, Any?>?)?.get("application/json") as Map<String, Any?>?)?.get("schema") as Map<String, Any?>?
        val type = schema?.let { type(it, "$where response") } ?: "JsonObject"
        return type to serializer(type)
    }

    private fun serializer(type: String): String =
        when {
            type.endsWith("?") -> fail("nullable top-level type $type")
            type.startsWith("List<") -> "ListSerializer(${serializer(type.removePrefix("List<").removeSuffix(">"))})"
            type.startsWith("Map<String, ") -> "MapSerializer(String.serializer(), ${serializer(type.removePrefix("Map<String, ").removeSuffix(">"))})"
            type == "kotlinx.serialization.json.JsonElement" -> "kotlinx.serialization.json.JsonElement.serializer()"
            else -> "$type.serializer()"
        }

    private fun camel(name: String): String =
        name.split('_', '-').filter { it.isNotEmpty() }.mapIndexed { index, part -> if (index == 0) part else capital(part) }.joinToString("")

    private fun capital(text: String): String = text.replaceFirstChar { it.uppercase() }

    private fun escape(name: String): String = if (name in KEYWORDS) "`$name`" else name

    private fun fail(message: String): Nothing = throw GradleException("openapi.json: $message")

    private companion object {
        val METHODS = setOf("get", "post", "put", "patch", "delete")
        val KEYWORDS = setOf("as", "break", "class", "continue", "do", "else", "false", "for", "fun", "if", "in", "interface", "is", "null", "object", "package", "return", "super", "this", "throw", "true", "try", "typealias", "typeof", "val", "var", "when", "while")
        val unsupported = listOf("oneOf", "allOf", "anyOf", "enum", "discriminator")
    }
}
