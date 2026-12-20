package io.github.nakulov.strata.sample.payment.confirm.feature.confirm.saving

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model.ConfirmState
import io.kotest.core.spec.style.BehaviorSpec

class ConfirmSaverSpec : BehaviorSpec({
    val saver = ConfirmSaver()

    shouldReturnTest(
        expected = ConfirmSaved(isHintShown = true),
        options = TestOptions(name = "save отдаёт раскрытие пояснения"),
    ) {
        saver.save(ConfirmState(isHintShown = true))
    }

    shouldReturnTest(
        expected = ConfirmState(isHintShown = true),
        options = TestOptions(name = "restore берёт сохранённое раскрытие"),
    ) {
        saver.restore(
            initial = ConfirmState(isHintShown = false),
            saved = ConfirmSaved(isHintShown = true),
        )
    }
})
