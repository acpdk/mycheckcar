package dev.acpdk.backend.privacy

import dev.acpdk.backend.api.Api
import dev.acpdk.backend.session.text
import dev.acpdk.net.Problem
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject

internal class Erasure(val status: String, val dueAt: String)

internal suspend fun erasure(api: Api): Erasure? =
    try {
        val reply: JsonObject = api.getPrivacyErasure().jsonObject
        Erasure(reply.text("status").orEmpty(), reply.text("due_at").orEmpty())
    } catch (problem: Problem) {
        if (problem.isType("not-found")) null else throw problem
    }
