package io.github.nakulov.strata.navigation.host

import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.strata.navigation.TABS_ID
import io.github.nakulov.strata.navigation.makeHomeOnlyState
import io.github.nakulov.strata.navigation.makeTreeState
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

class ContainerOwnersSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val store = ViewModelStore()
    val owner = mockk<ViewModelStoreOwner> {
        every { viewModelStore } returns store
    }
    val owners = ContainerOwners()

    given(name = "контейнер в композиции") {
        owners.register(TABS_ID, owner)
        shouldReturnTest(expected = store) {
            owners.createParentOwner(TABS_ID)
                .viewModelStore
        }
    }
    given(name = "контейнер остался в дереве") {
        owners.register(TABS_ID, owner)
        owners.retainIn(makeTreeState())
        shouldReturnTest(expected = store) {
            owners.createParentOwner(TABS_ID)
                .viewModelStore
        }
    }
    given(name = "контейнер ушёл из дерева") {
        owners.register(TABS_ID, owner)
        owners.retainIn(makeHomeOnlyState())
        shouldThrowWithMessageTest<IllegalStateException>(message = CONTAINER_NOT_COMPOSED_MESSAGE) {
            owners.createParentOwner(TABS_ID)
                .viewModelStore
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(
        message = CONTAINER_NOT_COMPOSED_MESSAGE,
        options = TestOptions(name = "контейнер ещё не в композиции"),
    ) {
        owners.createParentOwner(TABS_ID)
            .viewModelStore
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = NOT_IN_CONTAINER_MESSAGE) {
        owners.createParentOwner(containerId = null)
            .viewModelStore
    }
})
