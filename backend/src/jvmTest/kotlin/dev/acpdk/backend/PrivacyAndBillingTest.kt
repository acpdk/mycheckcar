package dev.acpdk.backend

import dev.acpdk.backend.api.OrgDetail
import dev.acpdk.backend.billing.Billing
import dev.acpdk.backend.billing.Plan
import dev.acpdk.backend.privacy.erasure
import dev.acpdk.backend.session.Account
import dev.acpdk.backend.session.SessionStore
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PrivacyAndBillingTest {
    private val backend = FakeBackend()
    private val store = SessionStore(MemorySecrets(), temporaryPreferences())
    private val account = Account(backend.engine, "https://app.example.com", "Notes/1.0 (Test)", store)

    private fun org(vararg permissions: String) =
        OrgDetail(
            createdAt = "2026-11-27T10:00:00Z",
            id = "o1",
            name = "Ada",
            owner = true,
            permissions = permissions.toList(),
            personal = true,
            requireDeviceBoundAdmins = false,
            requireMfa = false,
        )

    @Test
    fun planStaysHiddenWithoutBillingRead() =
        runTest {
            val billing = Billing(account.api)
            billing.load(org("org.update"))
            assertEquals(Plan.Hidden, billing.plan.value)
            assertTrue(backend.requests.isEmpty())
        }

    @Test
    fun planLoadsTheEntitlementsOfTheActiveOrganization() =
        runTest {
            backend.handler = {
                json("""{"checkout":null,"entitlements":{"features":["export"],"limits":{"seats":5},"plans":["pro"]},"subscriptions":[]}""")
            }
            val billing = Billing(account.api)
            billing.load(org(Billing.BILLING_READ))
            val plan = assertIs<Plan.Known>(billing.plan.value)
            assertEquals(listOf("export"), plan.overview.entitlements.features)
            assertEquals("/api/v1/orgs/o1/billing", backend.requests.single().url.encodedPath)
        }

    @Test
    fun planIsHiddenWhenTheBackendRefuses() =
        runTest {
            backend.handler = { problem("forbidden", HttpStatusCode.Forbidden) }
            val billing = Billing(account.api)
            billing.load(org(Billing.BILLING_READ))
            assertEquals(Plan.Hidden, billing.plan.value)
            billing.load(null)
            assertEquals(Plan.Unknown, billing.plan.value)
        }

    @Test
    fun erasureIsAbsentUntilScheduled() =
        runTest {
            backend.handler = { problem("not-found", HttpStatusCode.NotFound) }
            assertNull(erasure(account.api))
            backend.handler = { json("""{"id":"x1","due_at":"2026-12-27T10:00:00Z","status":"scheduled"}""") }
            val scheduled = erasure(account.api)
            assertEquals("scheduled", scheduled?.status)
            assertEquals("2026-12-27T10:00:00Z", scheduled?.dueAt)
        }
}
