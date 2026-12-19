package io.github.nakulov.strata.sample.wizard.api.model

import io.github.nakulov.kotestkit.serialization.withJson
import io.kotest.core.spec.style.BehaviorSpec

class WizardResultSpec : BehaviorSpec({
    // Незабранный результат попадает в сохранённое дерево: образец ловит смену формата.
    withJson {
        shouldDecodeTest(resource = "wizard/result.json", expected = WizardResult(marks = 2))
        shouldEncodeTest(value = WizardResult(marks = 2), resource = "wizard/result.json")
    }
})
