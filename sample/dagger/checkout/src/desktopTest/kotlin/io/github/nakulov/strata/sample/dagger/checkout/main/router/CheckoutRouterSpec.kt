package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.command.IfExists
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutResult
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class CheckoutRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val navigator = RecordingNavigator()
    val router = CheckoutRouter(navigator, mockk<StrataScreenLogger>())

    withGivens(
        nameFn = { case -> "новость: ${case.arg1}" },
        case(
            arg1 = CheckoutNavigation.OpenReview,
            arg2 = NavigationCommand.OnChild(
                command = NavigationCommand.Push(route = ReviewRoute, ifExists = IfExists.PopTo),
            ),
        ),
        case(
            arg1 = CheckoutNavigation.ReturnToDelivery,
            arg2 = NavigationCommand.OnChild(command = NavigationCommand.Pop()),
        ),
        case(arg1 = CheckoutNavigation.Finished, arg2 = NavigationCommand.Pop(result = CheckoutResult)),
        case(arg1 = CheckoutNavigation.Closed, arg2 = NavigationCommand.Pop()),
    ) { news, command ->
        `when` {
            router.onNavigation(news)
            then {
                navigator.commands shouldBe listOf(command)
            }
        }
    }
})
