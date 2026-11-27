package dev.acpdk.backend

import dev.acpdk.backend.api.CodeInput
import dev.acpdk.backend.api.Invite
import dev.acpdk.backend.api.Update
import dev.acpdk.backend.billing.Billing
import dev.acpdk.backend.billing.Plan
import dev.acpdk.backend.orgs.Organizations
import dev.acpdk.backend.privacy.ExportSource
import dev.acpdk.backend.privacy.erasure
import dev.acpdk.backend.session.Account
import dev.acpdk.backend.session.AccountState
import dev.acpdk.backend.session.Ceremonies
import dev.acpdk.backend.session.SessionStore
import dev.acpdk.backend.session.text
import dev.acpdk.core.links.Link
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import java.io.File
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class LiveOrganizationsTest {
    private val origin: String? = System.getenv("E2E_BACKEND_ORIGIN")
    private val mailLog: String? = System.getenv("E2E_MAIL_LOG")
    private val password = "quiet violet harbor lamp"

    private class Device(val account: Account, val ceremonies: Ceremonies, val organizations: Organizations)

    private fun device(): Device {
        val secrets = MemorySecrets()
        val preferences = temporaryPreferences()
        val store = SessionStore(secrets, preferences)
        val account = Account(OkHttp.create(), requireNotNull(origin), "Notes/0.1.0 (Live)", store)
        val ceremonies = Ceremonies(account, store, FakePasskeys(), FakeBrowser { null }, "app.example.com")
        return Device(account, ceremonies, Organizations(account.api, preferences, secrets))
    }

    private fun count(path: String) = Regex("$path#token=").findAll(File(requireNotNull(mailLog)).readText()).count()

    private suspend fun tokenAfter(path: String, previous: Int): String {
        repeat(ATTEMPTS) {
            val log = File(requireNotNull(mailLog)).readText()
            val tokens = Regex("$path#token=([A-Za-z0-9._-]+)").findAll(log).map { it.groupValues[1] }.toList()
            if (tokens.size > previous) return tokens.last()
            withContext(Dispatchers.IO) { Thread.sleep(POLL) }
        }
        error("No new $path link in the mail log")
    }

    private suspend fun register(device: Device, email: String) {
        val before = count("/verify-email")
        device.ceremonies.signUp("Live", email, password, "en")
        val token = tokenAfter("/verify-email", before)
        device.ceremonies.handle(requireNotNull(Link.parse("https://app.example.com/verify-email#token=$token")))
        assertIs<AccountState.SignedIn>(device.account.state.value)
    }

    @Test
    fun inviteSomeoneWhoAcceptsFromTheEmailLink() =
        runTest(timeout = TIMEOUT) {
            if (origin == null || mailLog == null) return@runTest
            val stamp = System.currentTimeMillis()
            val owner = device()
            register(owner, "owner-$stamp@example.com")
            owner.organizations.load()
            assertEquals(true, owner.organizations.active.value?.personal)
            owner.organizations.create("Live team $stamp")
            val team = requireNotNull(owner.organizations.active.value)
            assertEquals("Live team $stamp", team.name)
            val member = owner.account.api.getOrgsByOrgIdRoles(team.id).first { it.builtin == "member" }

            val invitations = count("/accept-invitation")
            owner.account.api.postOrgsByOrgIdInvitations(team.id, Invite("guest-$stamp@example.com", member.id))
            val invitation = tokenAfter("/accept-invitation", invitations)

            val guest = device()
            register(guest, "guest-$stamp@example.com")
            guest.organizations.keepInvitation(invitation)
            assertTrue(guest.organizations.acceptPending())
            assertEquals(team.id, guest.organizations.active.value?.id)

            val members = owner.account.api.getOrgsByOrgIdMembers(team.id)
            assertEquals(setOf("owner-$stamp@example.com", "guest-$stamp@example.com"), members.map { it.email }.toSet())
            assertEquals(member.id, members.first { it.email.startsWith("guest") }.roleId)
        }

    private suspend fun readyExport(device: Device): String {
        repeat(ATTEMPTS) {
            device.account.api.getPrivacyExports().firstOrNull { it.status == "ready" }?.let { return it.id }
            withContext(Dispatchers.IO) { Thread.sleep(POLL) }
        }
        error("The export never became ready")
    }

    @Test
    fun choosePrivacyExportDataAndScheduleThenCancelTheDeletion() =
        runTest(timeout = TIMEOUT) {
            if (origin == null || mailLog == null) return@runTest
            val device = device()
            register(device, "privacy-${System.currentTimeMillis()}@example.com")
            val api = device.account.api
            val consents = api.putPrivacyConsents(Update(true, "2026-11-25", "product_analytics"))
            assertTrue(consents.first { it.purpose == "product_analytics" }.granted)

            api.postPrivacyExports()
            val export = readyExport(device)
            assertTrue(api.getPrivacyExportsById(export).toString().contains("privacy-"))

            assertNull(erasure(api))
            api.postPrivacyErasure()
            assertEquals("scheduled", erasure(api)?.status)
            api.deletePrivacyErasure()
            assertNull(erasure(api))

            device.organizations.load()
            val personal = requireNotNull(device.organizations.active.value)
            val source = ExportSource.Organization(api, personal.id)
            source.request()
            assertEquals(1, source.list().size)
            val billing = Billing(api)
            billing.load(device.organizations.active.value)
            val plan = billing.plan.value
            assertTrue(plan is Plan.Known || plan == Plan.Hidden, "Unexpected plan $plan")
        }

    @Test
    fun turnOnTwoStepVerificationAndSignInWithARecoveryCode() =
        runTest(timeout = TIMEOUT) {
            if (origin == null || mailLog == null) return@runTest
            val email = "mfa-${System.currentTimeMillis()}@example.com"
            val phone = device()
            register(phone, email)
            val setup = phone.account.api.postAuthTotp().jsonObject
            val reply = phone.account.api.postAuthTotpConfirm(CodeInput(totp(requireNotNull(setup.text("secret")))))
            val codes = requireNotNull(reply["recovery_codes"]).jsonArray.map { (it as JsonPrimitive).content }
            assertEquals(RECOVERY_CODES, codes.size)
            phone.account.accept(reply)
            assertEquals(true, assertIs<AccountState.SignedIn>(phone.account.state.value).me.mfaEnabled)

            phone.account.signOut()
            phone.account.signIn(email, password)
            assertEquals(AccountState.SecondFactor, phone.account.state.value)
            phone.account.verifyCode(codes.first())
            assertIs<AccountState.SignedIn>(phone.account.state.value)
        }

    private fun totp(secret: String): String {
        val key = base32(secret)
        val counter = System.currentTimeMillis() / STEP_MILLIS
        val message = ByteArray(Long.SIZE_BYTES) { index -> (counter shr (Long.SIZE_BITS - Byte.SIZE_BITS * (index + 1))).toByte() }
        val hash = Mac.getInstance("HmacSHA1").apply { init(SecretKeySpec(key, "HmacSHA1")) }.doFinal(message)
        val offset = hash.last().toInt() and LOW_NIBBLE
        val binary = (hash[offset].toInt() and SIGN_MASK shl 24) or (hash[offset + 1].toInt() and BYTE shl 16) or
            (hash[offset + 2].toInt() and BYTE shl 8) or (hash[offset + 3].toInt() and BYTE)
        return (binary % MODULUS).toString().padStart(DIGITS, '0')
    }

    private fun base32(text: String): ByteArray {
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
        var buffer = 0
        var bits = 0
        val out = mutableListOf<Byte>()
        text.trimEnd('=').uppercase().forEach { char ->
            buffer = (buffer shl BASE32_BITS) or alphabet.indexOf(char)
            bits += BASE32_BITS
            if (bits >= Byte.SIZE_BITS) {
                out += (buffer shr (bits - Byte.SIZE_BITS)).toByte()
                bits -= Byte.SIZE_BITS
            }
        }
        return out.toByteArray()
    }

    private companion object {
        val TIMEOUT = 90.seconds
        const val ATTEMPTS = 40
        const val POLL = 250L
        const val STEP_MILLIS = 30_000L
        const val LOW_NIBBLE = 0x0f
        const val SIGN_MASK = 0x7f
        const val BYTE = 0xff
        const val MODULUS = 1_000_000
        const val DIGITS = 6
        const val BASE32_BITS = 5
        const val RECOVERY_CODES = 10
    }
}
