package io.github.nakulov.strata.sample.payment.confirm.feature.confirm.saving

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.serialization.withJson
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

    // Сохранённое состояние переживает смену версии: смена имени поля потеряла бы раскрытие пояснения.
    withJson {
        shouldDecodeTest(resource = "payment/confirm_saved.json", expected = ConfirmSaved(isHintShown = true))
        shouldEncodeTest(value = ConfirmSaved(isHintShown = true), resource = "payment/confirm_saved.json")
    }
})
