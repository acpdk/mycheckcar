package dev.acpdk.backend.billing

import dev.acpdk.backend.api.Api
import dev.acpdk.backend.api.OrgDetail
import dev.acpdk.backend.api.Overview
import dev.acpdk.net.Problem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

public sealed interface Plan {
    public data object Unknown : Plan

    public data object Hidden : Plan

    public data class Known(val overview: Overview) : Plan
}

public class Billing(private val api: Api) {
    private val current = MutableStateFlow<Plan>(Plan.Unknown)
    public val plan: StateFlow<Plan> = current.asStateFlow()

    public suspend fun load(org: OrgDetail?) {
        current.value =
            when {
                org == null -> Plan.Unknown
                BILLING_READ !in org.permissions -> Plan.Hidden
                else ->
                    try {
                        Plan.Known(api.getOrgsByOrgIdBilling(org.id))
                    } catch (problem: Problem) {
                        if (problem.isType("forbidden") || problem.isType("not-found")) Plan.Hidden else Plan.Unknown
                    }
            }
    }

    public companion object {
        public const val BILLING_READ: String = "billing.read"
    }
}
