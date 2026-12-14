package io.github.nakulov.strata.navigation.test

import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk

class TestNavigationHolderSpec : BehaviorSpec({
    val screens = Screens(setOf(screen<SampleRoute.First> { _ -> }, screen<SampleRoute.Second> { _ -> }))
    val logger = mockk<StrataNavigationLogger>(relaxUnitFun = true)

    shouldReturnTest(expected = CommandResult.Executed) {
        testNavigationHolder(
            screens,
            SampleRoute.First,
            logger,
        )
            .execute(NavigationCommand.Push(route = SampleRoute.Second))
    }
})
