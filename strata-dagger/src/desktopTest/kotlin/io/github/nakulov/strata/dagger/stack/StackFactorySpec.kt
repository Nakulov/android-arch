package io.github.nakulov.strata.dagger.stack

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.graph.makeMainStack
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.types.beTheSameInstanceAs
import io.mockk.mockk

class StackFactorySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val mainStack = makeMainStack(probe = mockk())
    val screens = mainStack.create()
        .screens

    shouldReturnTest(
        expected = beTheSameInstanceAs(screens).invert(),
        options = TestOptions(name = "каждый стек — со своим набором экранов"),
    ) {
        mainStack.create()
            .screens
    }
})
