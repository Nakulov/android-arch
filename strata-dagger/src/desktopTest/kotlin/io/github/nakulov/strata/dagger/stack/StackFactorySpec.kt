package io.github.nakulov.strata.dagger.stack

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.fixture.createStackOwner
import io.github.nakulov.strata.dagger.graph.makeAppComponent
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.types.beTheSameInstanceAs
import io.mockk.mockk

class StackFactorySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val component = makeAppComponent(probe = mockk())
    val owner = createStackOwner()
    val stack = component.getMainStack()
        .getOrCreate(owner)

    shouldReturnTest(
        expected = beTheSameInstanceAs(stack),
        options = TestOptions(name = "тот же владелец, новая фабрика — тот же стек"),
    ) {
        component.getMainStack()
            .getOrCreate(owner)
    }

    shouldReturnTest(
        expected = beTheSameInstanceAs(stack).invert(),
        options = TestOptions(name = "другой владелец — новый стек"),
    ) {
        component.getMainStack()
            .getOrCreate(owner = createStackOwner())
    }
})
