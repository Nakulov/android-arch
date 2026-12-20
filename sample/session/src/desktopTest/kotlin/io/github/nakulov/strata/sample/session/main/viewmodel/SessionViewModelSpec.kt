package io.github.nakulov.strata.sample.session.main.viewmodel

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.sample.session.login.router.LoginRoute
import io.github.nakulov.strata.sample.session.main.feature.session.SessionFeature
import io.github.nakulov.strata.sample.session.main.router.PaymentLauncher
import io.github.nakulov.strata.sample.session.main.router.SessionRouter
import io.github.nakulov.strata.sample.session.main.view.model.SessionViewState
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.test.runScreenTest
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verifySequence

class SessionViewModelSpec : BehaviorSpec({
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

    given(name = "вход, затем выход") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { SessionViewModel(SessionFeature()) },
            ) {
                create()
                viewModel.actions
                    .signIn()
                viewModel.actions
                    .signOut()
            }
            then {
                snapshot.viewState shouldBe SessionViewState(isSignedIn = false, history = listOf(CREATED_ENTRY))
                verifySequence {
                    holder.execute(NavigationCommand.NewStack(routes = listOf(homeRoute)))
                    holder.execute(NavigationCommand.NewStack(routes = listOf(LoginRoute)))
                }
            }
        }
    }

    given(name = "ошибка показана") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { SessionViewModel(SessionFeature()) },
            ) {
                create()
                viewModel.showError()
            }
            then {
                snapshot.viewState shouldBe SessionViewState(
                    isSignedIn = false,
                    history = listOf(CREATED_ENTRY),
                    error = "Сервис недоступен — попробуйте позже",
                )
            }
        }
    }

    given(name = "ошибка показана и закрыта") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { SessionViewModel(SessionFeature()) },
            ) {
                create()
                viewModel.showError()
                viewModel.dismissError()
            }
            then {
                snapshot.viewState shouldBe SessionViewState(isSignedIn = false, history = listOf(CREATED_ENTRY))
            }
        }
    }

    given(name = "нажато «Оплатить заказ»") {
        `when` {
            runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { SessionViewModel(SessionFeature()) },
            ) {
                create()
                viewModel.pay()
            }
            then {
                verifySequence { paymentLauncher.open(orderId = 7L) }
            }
        }
    }

    withGivens(
        nameFn = { case -> "результат оплаты: ${case.arg1}" },
        case(arg1 = 7L, arg2 = "оплачен заказ 7"),
        case(arg1 = null, arg2 = "оплата отменена"),
    ) { paidOrderId, expected ->
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { SessionViewModel(SessionFeature()) },
            ) {
                create()
                viewModel.applyPayment(paidOrderId)
            }
            then {
                snapshot.viewState shouldBe SessionViewState(
                    isSignedIn = false,
                    history = listOf(CREATED_ENTRY, expected),
                )
            }
        }
    }

    given(name = "экран показан и скрыт") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { SessionViewModel(SessionFeature()) },
            ) {
                create()
                visible()
                hidden(VisibilityReason.AppForeground)
            }
            then {
                snapshot.viewState shouldBe SessionViewState(
                    isSignedIn = false,
                    history = listOf(
                        CREATED_ENTRY,
                        "onVisible(Navigation)",
                        "onHidden(AppForeground)",
                    ),
                )
            }
        }
    }

    given(name = "убийство процесса после входа") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { SessionViewModel(SessionFeature()) },
            ) {
                create()
                viewModel.signIn()
                saveAndRecreate()
            }
            then {
                // Журнал начинается заново: сохраняется только вход.
                snapshot.viewState shouldBe SessionViewState(isSignedIn = true, history = listOf(CREATED_ENTRY))
            }
        }
    }
})
