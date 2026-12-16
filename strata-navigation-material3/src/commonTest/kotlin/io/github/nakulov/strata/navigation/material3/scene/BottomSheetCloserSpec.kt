package io.github.nakulov.strata.navigation.material3.scene

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verifySequence

class BottomSheetCloserSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val navigator = mockk<Navigator>()
    val closer = BottomSheetCloser(navigator)

    given(name = "запись sheet на вершине, просьба закрыть пришла дважды") {
        every { navigator.execute(any()) } returns CommandResult.Executed
        `when` {
            closer.close()
            closer.close()
            then {
                verifySequence { navigator.execute(NavigationCommand.Pop()) }
                closer.isClosed shouldBe true
            }
        }
    }

    given(name = "над sheet открыт другой экран") {
        every { navigator.execute(any()) } returns CommandResult.NotExecuted
        `when` {
            closer.close()
            then {
                verifySequence { navigator.execute(NavigationCommand.Pop()) }
                closer.isClosed shouldBe false
            }
        }
    }

    given(name = "запись sheet уже снята") {
        `when` {
            closer.markClosed()
            closer.close()
            then {
                confirmVerified(navigator)
                closer.isClosed shouldBe true
            }
        }
    }
})
