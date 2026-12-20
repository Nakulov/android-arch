package io.github.nakulov.strata.sample.session.main.router

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.sample.session.login.router.LoginRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verifySequence

class SessionRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val homeRoute = mockk<Route>()
    val holder = mockk<NavigationHolder> {
        every { execute(any()) } returns CommandResult.Executed
    }
    val paymentLauncher = mockk<PaymentLauncher>(relaxUnitFun = true)
    val router = SessionRouter(
        holder = holder,
        homeRoute = homeRoute,
        paymentLauncher = paymentLauncher,
        logger = logger,
    )

    withGivens(
        nameFn = { case -> "переход: ${case.arg1}" },
        case(arg1 = SessionNavigation.OpenHome, arg2 = homeRoute),
        case(arg1 = SessionNavigation.OpenLogin, arg2 = LoginRoute),
    ) { navigation, expected ->
        `when` {
            router.onNavigation(navigation)
            then {
                verifySequence { holder.execute(NavigationCommand.NewStack(routes = listOf(expected))) }
                confirmVerified(paymentLauncher)
            }
        }
    }

    given(name = "открыта оплата") {
        `when` {
            router.onNavigation(SessionNavigation.OpenPayment(orderId = 7L))
            then {
                verifySequence { paymentLauncher.open(orderId = 7L) }
                confirmVerified(holder)
            }
        }
    }
})
