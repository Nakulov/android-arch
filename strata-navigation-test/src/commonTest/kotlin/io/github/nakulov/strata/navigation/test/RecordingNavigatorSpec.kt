package io.github.nakulov.strata.navigation.test

import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

class RecordingNavigatorSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    given(name = "навигатор по умолчанию") {
        val navigator = RecordingNavigator()
        `when` {
            val result = navigator.execute(NavigationCommand.Pop())
            then {
                result shouldBe CommandResult.Executed
                navigator.commands shouldBe makeRecordedPops()
            }
        }
    }
    shouldReturnTest(expected = CommandResult.NotExecuted) {
        RecordingNavigator(resultFunction = { _ -> CommandResult.NotExecuted })
            .execute(NavigationCommand.Pop())
    }
})
