package io.github.nakulov.strata.dagger.stack

import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import io.github.nakulov.strata.dagger.graph.PartsProbe
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import io.mockk.verifySequence

@OptIn(StrataDaggerGeneratedApi::class)
class StackLifecycleSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val probe = mockk<PartsProbe>(relaxUnitFun = true)
    val lifecycle = StackLifecycle()

    given(name = "два подписчика, стек закрыт дважды") {
        lifecycle.onClose { probe.onReleased(FIRST_PART) }
        lifecycle.onClose { probe.onReleased(SECOND_PART) }
        `when` {
            lifecycle.close()
            lifecycle.close()
            then {
                verifySequence {
                    probe.onReleased(FIRST_PART)
                    probe.onReleased(SECOND_PART)
                }
            }
        }
    }

    given(name = "подписка на закрытый стек") {
        lifecycle.close()
        `when` {
            lifecycle.onClose { probe.onReleased(FIRST_PART) }
            then {
                verifySequence { probe.onReleased(FIRST_PART) }
            }
        }
    }

    // Ошибку подписчика стек не прячет: приложение падает на ней, а не живёт с незакрытым объектом.
    shouldThrowWithMessageTest<IllegalStateException>(message = CLOSE_ERROR) {
        lifecycle.onClose { error(CLOSE_ERROR) }
        lifecycle.close()
    }
})
