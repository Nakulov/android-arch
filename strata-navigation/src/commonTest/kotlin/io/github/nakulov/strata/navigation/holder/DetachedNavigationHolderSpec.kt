package io.github.nakulov.strata.navigation.holder

import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.navigation.StrataNavigationTestApi
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk

@OptIn(StrataNavigationTestApi::class)
class DetachedNavigationHolderSpec : BehaviorSpec({
    val screens = Screens(setOf(screen<TestRoute.Home> { _ -> }, screen<TestRoute.Picker> { _ -> }))
    val logger = mockk<StrataNavigationLogger>(relaxUnitFun = true)

    shouldReturnTest(expected = CommandResult.Executed) {
        createDetachedNavigationHolder(
            screens,
            TestRoute.Home,
            logger,
        )
            .execute(NavigationCommand.Push(route = TestRoute.Picker))
    }
})
