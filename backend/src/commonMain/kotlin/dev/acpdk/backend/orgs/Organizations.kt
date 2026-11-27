package dev.acpdk.backend.orgs

import dev.acpdk.backend.api.Accept
import dev.acpdk.backend.api.Api
import dev.acpdk.backend.api.CreateOrg
import dev.acpdk.backend.api.OrgDetail
import dev.acpdk.backend.api.OrgSummary
import dev.acpdk.backend.api.UpdateOrg
import dev.acpdk.backend.session.text
import dev.acpdk.core.storage.PreferenceKey
import dev.acpdk.core.storage.Preferences
import dev.acpdk.core.storage.SecretStore
import dev.acpdk.net.Problem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.jsonObject

public class Organizations(
    public val api: Api,
    private val preferences: Preferences,
    private val secrets: SecretStore,
) {
    private val all = MutableStateFlow(emptyList<OrgSummary>())
    private val current = MutableStateFlow<OrgDetail?>(null)
    public val list: StateFlow<List<OrgSummary>> = all.asStateFlow()
    public val active: StateFlow<OrgDetail?> = current.asStateFlow()

    public suspend fun load() {
        val orgs = api.getOrgs()
        all.value = orgs
        val preferred = preferences.value(ACTIVE).first()
        val chosen = orgs.firstOrNull { it.id == preferred } ?: orgs.firstOrNull { it.personal } ?: orgs.firstOrNull()
        current.value = chosen?.let { api.getOrgsByOrgId(it.id) }
    }

    public suspend fun switchTo(id: String) {
        preferences.set(ACTIVE, id)
        load()
    }

    public suspend fun refreshActive() {
        current.value?.let { current.value = api.getOrgsByOrgId(it.id) }
        all.value = api.getOrgs()
    }

    public suspend fun create(name: String) {
        val id = api.postOrgs(CreateOrg(name.trim())).jsonObject.text(ID) ?: throw Problem(Problem.MALFORMED, 0, "No organization id")
        switchTo(id)
    }

    public suspend fun update(id: String, change: UpdateOrg) {
        api.patchOrgsByOrgId(id, change)
        refreshActive()
    }

    public suspend fun delete(id: String) {
        api.deleteOrgsByOrgId(id)
        preferences.set(ACTIVE, "")
        load()
    }

    public suspend fun keepInvitation(token: String) {
        secrets.write(INVITATION, token)
    }

    public suspend fun acceptPending(): Boolean {
        val token = secrets.read(INVITATION) ?: return false
        secrets.delete(INVITATION)
        val reply = api.postInvitationsAccept(Accept(token)).jsonObject
        val id = reply.text(ORG_ID) ?: throw Problem(Problem.MALFORMED, 0, "No organization id")
        switchTo(id)
        return true
    }

    public suspend fun clear() {
        all.value = emptyList()
        current.value = null
        preferences.set(ACTIVE, "")
    }

    public companion object {
        public const val ORG_UPDATE: String = "org.update"
        public const val ORG_DELETE: String = "org.delete"
        public const val MEMBERS_READ: String = "members.read"
        public const val MEMBERS_INVITE: String = "members.invite"
        public const val MEMBERS_MANAGE: String = "members.manage"
        private const val ID = "id"
        private const val ORG_ID = "org_id"
        private const val INVITATION = "invitation"
        private val ACTIVE = PreferenceKey("backend.org", "", { it }, { it })
    }
}
