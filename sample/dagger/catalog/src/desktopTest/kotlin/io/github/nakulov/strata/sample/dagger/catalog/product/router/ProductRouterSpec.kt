package io.github.nakulov.strata.sample.dagger.catalog.product.router

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.command.TargetStack
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.dagger.catalog.CheckoutTestRoute
import io.github.nakulov.strata.sample.dagger.catalog.product.view.ProductActions
import io.github.nakulov.strata.sample.dagger.checkout.api.CheckoutContract
import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutInput
import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutResult
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verifySequence

class ProductRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
    val actions = mockk<ProductActions>(relaxUnitFun = true)
    val checkout = mockk<CheckoutContract> {
        every { createRoute(CheckoutInput(productId = 2, quantity = 3)) } returns CheckoutTestRoute
    }
    val navigator = RecordingNavigator()
    val router = ProductRouter(
        navigator,
        checkout,
        logger,
    )

    withGivens(
        nameFn = { case -> "новость: ${case.arg1}" },
        case(
            arg1 = ProductNavigation.OpenCheckout(productId = 2, quantity = 3),
            arg2 = NavigationCommand.OnTop(
                push = NavigationCommand.Push(route = CheckoutTestRoute),
                stack = TargetStack.Root,
            ),
        ),
        case(arg1 = ProductNavigation.Closed, arg2 = NavigationCommand.Pop()),
    ) { news, command ->
        `when` {
            router.onNavigation(news)
            then {
                navigator.commands shouldBe listOf(command)
            }
        }
    }

    given(name = "заказ оформлен") {
        `when` {
            router.onResult(CheckoutResult, actions)
            then {
                verifySequence { actions.showOrdered() }
            }
        }
    }

    given(name = "результат чужого экрана") {
        `when` {
            router.onResult(mockk<NavigationResult>(), actions)
            then {
                verifySequence { logger.warn(message = any()) }
                confirmVerified(actions)
            }
        }
    }
})
