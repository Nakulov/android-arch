package io.github.nakulov.strata.navigation.host.saving

import androidx.compose.runtime.saveable.SaveableStateHolder
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.INNER_TABS_ID
import io.github.nakulov.strata.navigation.TABS_ID
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence

class ContainerStatesSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val state = mockk<ContainerState>()
    val stateHolder = mockk<SaveableStateHolder> {
        every { keys } returns setOf(TABS_ID, INNER_TABS_ID)
        justRun { removeState(any()) }
    }
    val states = ContainerStates(stateHolder)

    given(name = "контейнер остался в дереве") {
        states.register(TABS_ID, state)
        states.retain(setOf(TABS_ID))
        shouldReturnTest(expected = state) {
            states.require(TABS_ID)
        }
    }
    given(name = "контейнер ушёл из дерева") {
        states.register(TABS_ID, state)
        states.retain(emptySet())
        shouldThrowWithMessageTest<IllegalStateException>(message = NO_CONTAINER_STATE_MESSAGE) {
            states.require(TABS_ID)
        }
    }
    given(name = "один из двух контейнеров ушёл — удаляется только его сохранённое") {
        `when` {
            states.retain(setOf(TABS_ID))
            then {
                verifySequence {
                    stateHolder.keys
                    stateHolder.removeState(INNER_TABS_ID)
                }
            }
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(
        message = NO_CONTAINER_STATE_MESSAGE,
        options = TestOptions(name = "контейнер не в дереве"),
    ) {
        states.require(TABS_ID)
    }
})
