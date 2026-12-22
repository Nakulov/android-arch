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
import io.github.nakulov.strata.sample.session.main.view.SessionActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence

class SessionRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек, кроме ожидаемого предупреждения: лишнее предупреждение роняет тест.
    val logger = mockk<StrataScreenLogger> {
        justRun { warn(message = SESSION_UNHANDLED_MESSAGE) }
    }
    val homeRoute = mockk<Route>()
    val holder = mockk<NavigationHolder> {
        every { execute(any()) } returns CommandResult.Executed
    }
    val actions = mockk<SessionActions>(relaxUnitFun = true)
    val router = SessionRouter(
        holder = holder,
        homeRoute = homeRoute,
        logger = logger,
    )

    withGivens(
        nameFn = { case -> "переход: ${case.arg1}" },
        case(arg1 = SessionNavigation.OpenHome, arg2 = NavigationCommand.NewStack(routes = listOf(homeRoute))),
        case(arg1 = SessionNavigation.OpenLogin, arg2 = NavigationCommand.NewStack(routes = listOf(LoginRoute))),
        case(
            arg1 = SessionNavigation.OpenPayment(orderId = 7L),
            arg2 = NavigationCommand.Push(route = PaymentRoute(orderId = 7L)),
        ),
    ) { navigation, expected ->
        `when` {
            router.onNavigation(navigation)
            then {
                verifySequence { holder.execute(expected) }
            }
        }
    }
    withGivens(
        nameFn = { case -> "ответ оплаты: ${case.arg1}" },
        case(arg1 = PaymentResult(paidOrderId = 7L), arg2 = 7L),
        case(arg1 = PaymentResult(paidOrderId = null), arg2 = null),
    ) { result, expected ->
        `when` {
            router.onResult(result, actions)
            then {
                verifySequence { actions.applyPayment(paidOrderId = expected) }
            }
        }
    }
    given(name = "результат чужого экрана") {
        `when` {
            router.onResult(SessionForeignResult, actions)
            then {
                verifySequence { logger.warn(message = SESSION_UNHANDLED_MESSAGE) }
                confirmVerified(actions)
            }
        }
    }
})
