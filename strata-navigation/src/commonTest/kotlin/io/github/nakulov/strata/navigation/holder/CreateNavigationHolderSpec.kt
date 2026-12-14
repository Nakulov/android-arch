package io.github.nakulov.strata.navigation.holder

import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verifySequence

class CreateNavigationHolderSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val logger = mockk<StrataNavigationLogger>(relaxUnitFun = true)
    val idSupplier = mockk<() -> String> {
        every { this@mockk() } returns CREATE_HOLDER_CREATED_ID
    }

    shouldReturnTest(expected = makeCreateHolderCreatedState()) {
        createNavigationHolder(
            screens = makeCreateHolderScreens(),
            start = TestRoute.Home,
            savedText = null,
            logger = logger,
            idSupplier = idSupplier,
        )
            .state
            .value
    }
    shouldReturnTest(expected = makeCreateHolderSavedState()) {
        createNavigationHolder(
            screens = makeCreateHolderScreens(),
            start = TestRoute.Home,
            savedText = CREATE_HOLDER_SAVED_JSON,
            logger = logger,
        )
            .state
            .value
    }
    given(name = "сохранённое дерево не читается") {
        `when` {
            val holder = createNavigationHolder(
                screens = makeCreateHolderScreens(),
                start = TestRoute.Home,
                savedText = CREATE_HOLDER_BROKEN_JSON,
                logger = logger,
                idSupplier = idSupplier,
            )
            then {
                holder.state
                    .value shouldBe makeCreateHolderCreatedState()
                verifySequence { logger.warn(any()) }
            }
        }
    }
})
