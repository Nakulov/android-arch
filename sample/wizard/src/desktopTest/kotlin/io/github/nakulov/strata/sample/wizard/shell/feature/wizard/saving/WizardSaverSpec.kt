package io.github.nakulov.strata.sample.wizard.shell.feature.wizard.saving

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardState
import io.github.nakulov.strata.sample.wizard.step.router.WizardStepRoute
import io.kotest.core.spec.style.BehaviorSpec

class WizardSaverSpec : BehaviorSpec({
    val saver = WizardSaver()
    val steps = listOf(WizardStepRoute.First, WizardStepRoute.Second)

    shouldReturnTest(expected = WizardSaved(marks = 2), options = TestOptions(name = "save отдаёт только счёт")) {
        saver.save(WizardState(steps = steps, marks = 2))
    }

    shouldReturnTest(
        expected = WizardState(steps = steps, marks = 2),
        options = TestOptions(name = "restore берёт счёт, шаги — из начального состояния"),
    ) {
        saver.restore(initial = WizardState(steps = steps, marks = 0), saved = WizardSaved(marks = 2))
    }

    // Сохранённый счёт переживает смену версии: до WizardSaved в этом же формате сохранялось само состояние.
    withJson {
        shouldDecodeTest(resource = "wizard/wizard_saved.json", expected = WizardSaved(marks = 2))
        shouldEncodeTest(value = WizardSaved(marks = 2), resource = "wizard/wizard_saved.json")
    }
})
