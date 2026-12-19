package io.github.nakulov.strata.sample.session.login.feature.login.saving

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.session.login.feature.login.model.LoginState
import io.kotest.core.spec.style.BehaviorSpec

class LoginSaverSpec : BehaviorSpec({
    val saver = LoginSaver()

    shouldReturnTest(
        expected = LoginSaved(isHintShown = true),
        options = TestOptions(name = "save отдаёт раскрытие пояснения"),
    ) {
        saver.save(LoginState(isHintShown = true))
    }

    shouldReturnTest(
        expected = LoginState(isHintShown = true),
        options = TestOptions(name = "restore берёт сохранённое раскрытие"),
    ) {
        saver.restore(
            initial = LoginState(isHintShown = false),
            saved = LoginSaved(isHintShown = true),
        )
    }
})
