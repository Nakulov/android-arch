package io.github.nakulov.strata.dagger.ksp.activity

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileAndroid
import io.kotest.core.spec.style.BehaviorSpec

class FindActivityMessagesSpec : BehaviorSpec({
    // Все ошибки сразу: иначе их пришлось бы исправлять по одной за сборку.
    shouldReturnTest(
        expected = makeMistakenActivityErrors(),
        options = TestOptions(name = "private класс и стек, @ScreenScope на View, @StackScope на частях"),
    ) {
        compileAndroid(SCREEN_CODE, makeMistakenActivity()).outcome
    }
})
