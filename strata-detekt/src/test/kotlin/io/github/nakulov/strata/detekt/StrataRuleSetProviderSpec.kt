package io.github.nakulov.strata.detekt

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec

class StrataRuleSetProviderSpec : BehaviorSpec({
    shouldReturnTest(makeStrataRuleSetId(), options = TestOptions(name = "имя набора")) {
        StrataRuleSetProvider().ruleSetId
    }

    shouldReturnTest(STRATA_REGISTRATION, options = TestOptions(name = "набор зарегистрирован для detekt")) {
        StrataRuleSetProvider::class.java
            .getResource(/* name = */ "/META-INF/services/dev.detekt.api.RuleSetProvider")
            ?.readText()
    }

    shouldReturnTest(makeStrataRuleNames(), options = TestOptions(name = "правила набора")) {
        StrataRuleSetProvider().instance()
            .rules
            .keys
    }

    shouldReturnTest(STRATA_CONFIG, options = TestOptions(name = "конфиг в jar включает каждое правило")) {
        StrataRuleSetProvider::class.java
            .getResource(/* name = */ "/config/config.yml")
            ?.readText()
    }
})
