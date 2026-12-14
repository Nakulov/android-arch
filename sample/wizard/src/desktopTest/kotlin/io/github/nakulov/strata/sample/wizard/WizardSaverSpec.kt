package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec

class WizardSaverSpec : BehaviorSpec({
    val saver = WizardSaver()

    shouldReturnTest(
        expected = WizardState(marks = 2),
        options = TestOptions(name = "save отдаёт состояние как есть"),
    ) {
        saver.save(WizardState(marks = 2))
    }

    shouldReturnTest(
        expected = WizardState(marks = 3),
        options = TestOptions(name = "restore берёт сохранённое"),
    ) {
        saver.restore(initial = WizardState(marks = 0), saved = WizardState(marks = 3))
    }
})
