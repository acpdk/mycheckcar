package dev.acpdk.rules

import dev.detekt.api.RuleName
import dev.detekt.api.RuleSet
import dev.detekt.api.RuleSetId
import dev.detekt.api.RuleSetProvider

class BoilerplateRules : RuleSetProvider {
    override val ruleSetId: RuleSetId = RuleSetId("boilerplate")

    override fun instance(): RuleSet = RuleSet(ruleSetId, mapOf(RuleName("NoComments") to ::NoComments))
}
