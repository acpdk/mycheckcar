package dev.acpdk.backend

import dev.acpdk.backend.orgs.Organizations
import dev.acpdk.backend.session.Account
import dev.acpdk.backend.session.SessionStore
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class OrganizationsTest {
    private val backend = FakeBackend()
    private val secrets = MemorySecrets()
    private val preferences = temporaryPreferences()
    private val account = Account(backend.engine, "https://app.example.com", "Notes/1.0 (Test)", SessionStore(secrets, preferences))
    private fun organizations() = Organizations(account.api, preferences, secrets)

    private var created = false

    private val orgs: String
        get() {
            val team = """{"id":"team","name":"Team","personal":false,"role":"Admin"}"""
            val personal = """{"id":"me","name":"Ada","personal":true,"role":"Owner"}"""
            val new = """{"id":"new","name":"New","personal":false,"role":"Owner"}"""
            return listOfNotNull(team, personal, new.takeIf { created }).joinToString(",", "[", "]")
        }

    private fun detail(id: String) =
        """{"id":"$id","name":"$id","personal":${id == "me"},"owner":true,"permissions":["org.update"],"created_at":"2026-11-27T10:00:00Z","require_mfa":false,"require_device_bound_admins":false}"""

    private fun respond(request: HttpRequestData): String =
        when {
            request.url.encodedPath == "/api/v1/orgs" && request.method == HttpMethod.Post -> """{"id":"new"}""".also { created = true }
            request.url.encodedPath == "/api/v1/orgs" -> orgs
            request.url.encodedPath == "/api/v1/invitations/accept" -> """{"org_id":"team"}"""
            request.url.encodedPath.startsWith("/api/v1/orgs/") -> detail(request.url.encodedPath.removePrefix("/api/v1/orgs/"))
            else -> error(request.url)
        }

    @Test
    fun startsInThePersonalOrganization() =
        runTest {
            backend.handler = { json(respond(it)) }
            val organizations = organizations()
            organizations.load()
            assertEquals("me", organizations.active.value?.id)
            assertEquals(2, organizations.list.value.size)
        }

    @Test
    fun remembersTheChosenOrganization() =
        runTest {
            backend.handler = { json(respond(it)) }
            organizations().switchTo("team")
            val again = organizations()
            again.load()
            assertEquals("team", again.active.value?.id)
        }

    @Test
    fun creatingSwitchesToTheNewOrganization() =
        runTest {
            backend.handler = { json(respond(it), if (it.method == HttpMethod.Post) HttpStatusCode.Created else HttpStatusCode.OK) }
            val organizations = organizations()
            organizations.create(" New ")
            assertEquals("new", organizations.active.value?.id)
        }

    @Test
    fun pendingInvitationIsAcceptedOnceAndOpened() =
        runTest {
            backend.handler = { json(respond(it)) }
            val organizations = organizations()
            assertFalse(organizations.acceptPending())
            organizations.keepInvitation("invite-token")
            assertTrue(organizations.acceptPending())
            assertEquals("team", organizations.active.value?.id)
            assertNull(secrets.values["invitation"])
            assertFalse(organizations.acceptPending())
        }

    @Test
    fun clearingForgetsEverything() =
        runTest {
            backend.handler = { json(respond(it)) }
            val organizations = organizations()
            organizations.switchTo("team")
            organizations.clear()
            assertNull(organizations.active.value)
            organizations.load()
            assertEquals("me", organizations.active.value?.id)
        }
}
