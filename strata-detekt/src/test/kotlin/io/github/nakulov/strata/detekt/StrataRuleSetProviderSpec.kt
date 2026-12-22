package io.github.nakulov.strata.detekt

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.kotest.core.spec.style.BehaviorSpec

class StrataRuleSetProviderSpec : BehaviorSpec({
    shouldReturnTest(makeStrataRuleSetId(), options = TestOptions(name = "имя набора")) {
        StrataRuleSetProvider().ruleSetId
    }

    withGivens(
        nameFn = { case -> "ресурс: ${case.arg2}" },
        case(
            arg1 = "набор зарегистрирован для detekt",
            arg2 = "/META-INF/services/dev.detekt.api.RuleSetProvider",
            arg3 = STRATA_REGISTRATION,
        ),
        case(
            arg1 = "конфиг в jar включает каждое правило",
            arg2 = "/config/config.yml",
            arg3 = STRATA_CONFIG,
        ),
    ) { name, path, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            StrataRuleSetProvider::class.java
                .getResource(path)
                ?.readText()
        }
    }

    shouldReturnTest(makeStrataRuleNames(), options = TestOptions(name = "правила набора")) {
        StrataRuleSetProvider().instance()
            .rules
            .keys
    }
})
