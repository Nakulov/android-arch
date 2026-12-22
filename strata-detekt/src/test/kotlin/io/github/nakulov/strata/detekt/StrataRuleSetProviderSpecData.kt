package io.github.nakulov.strata.detekt

import dev.detekt.api.RuleName
import dev.detekt.api.RuleSetId

const val STRATA_REGISTRATION = "io.github.nakulov.strata.detekt.StrataRuleSetProvider\n"

const val STRATA_CONFIG = """strata:
  FeatureOnlyPassesParts:
    active: true
  SingleActionMarker:
    active: true
"""

fun makeStrataRuleSetId(): RuleSetId {
    return RuleSetId(value = "strata")
}

fun makeStrataRuleNames(): Set<RuleName> {
    return setOf(RuleName(value = "FeatureOnlyPassesParts"), RuleName(value = "SingleActionMarker"))
}
