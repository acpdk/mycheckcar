package dev.acpdk.backend.privacy

import dev.acpdk.backend.api.Api
import dev.acpdk.backend.api.ExportView
import kotlinx.serialization.json.JsonObject

internal sealed class ExportSource(val prefix: String) {
    abstract suspend fun list(): List<ExportView>

    abstract suspend fun request()

    abstract suspend fun document(id: String): JsonObject

    class Personal(private val api: Api) : ExportSource("export") {
        override suspend fun list() = api.getPrivacyExports()

        override suspend fun request() {
            api.postPrivacyExports()
        }

        override suspend fun document(id: String) = api.getPrivacyExportsById(id)
    }

    class Organization(private val api: Api, private val orgId: String) : ExportSource("organization-export") {
        override suspend fun list() = api.getOrgsByOrgIdExports(orgId)

        override suspend fun request() {
            api.postOrgsByOrgIdExports(orgId)
        }

        override suspend fun document(id: String) = api.getOrgsByOrgIdExportsById(orgId, id)
    }
}
