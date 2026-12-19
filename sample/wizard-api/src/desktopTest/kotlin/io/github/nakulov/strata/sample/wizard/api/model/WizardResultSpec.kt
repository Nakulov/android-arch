package io.github.nakulov.strata.sample.wizard.api.model

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

class WizardResultSpec : BehaviorSpec({
    given(name = "результат с двумя отметками") {
        `when` {
            val result = WizardResult(marks = 2)
            then {
                result.marks shouldBe 2
            }
        }
    }

    // Незабранный результат попадает в сохранённое дерево: образец ловит смену формата.
    withJson {
        shouldDecodeTest(resource = "wizard/result.json", expected = WizardResult(marks = 2))
        shouldEncodeTest(value = WizardResult(marks = 2), resource = "wizard/result.json")
    }
})
