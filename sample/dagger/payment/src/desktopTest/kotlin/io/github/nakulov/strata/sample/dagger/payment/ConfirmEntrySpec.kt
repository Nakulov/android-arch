package io.github.nakulov.strata.sample.dagger.payment

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.payment.confirm.router.ConfirmRoute
import io.github.nakulov.strata.sample.dagger.payment.session.PaymentSession
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class ConfirmEntrySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val orders = MutableStateFlow(listOf(makePaidMugOrder(), makeKettleOrder()))
    val storage = mockk<OrderStorage> {
        every { observeOrders() } returns orders
        justRun { markPaid(KETTLE_ORDER_ID) }
    }
    val session = mockk<PaymentSession> {
        every { id } returns 7
        justRun { pay(any()) }
    }
    val component = DaggerPaymentTestComponent.factory()
        .create(storage, session)
    // Мок без заглушек: предупреждение держателя роняет тест.
    val holder = testNavigationHolder(
        Screens(component.screens()),
        createPaymentStartRoute(KETTLE_ORDER_ID),
        mockk<StrataNavigationLogger>(),
    )

    given(name = "заказ оплачен") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(PAY_TEXT).performClick()
                waitForIdle()
                orders.value = listOf(makePaidMugOrder(), makeKettleOrder(isPaid = true))
                waitForIdle()
                then {
                    // Порядок вызовов оплаты проверяет ConfirmFeatureSpec, здесь — что кнопка до неё доходит.
                    verify(exactly = 1) { storage.markPaid(KETTLE_ORDER_ID) }
                    onNodeWithText(SESSION_TEXT).assertExists()
                    onNodeWithText(KETTLE_TEXT).assertExists()
                    onNodeWithText(PAID_TEXT).assertExists()
                    onNodeWithText(PAY_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "касса начата с заказа") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                waitForIdle()
                then {
                    onNodeWithText(KETTLE_TEXT).assertExists()
                    onNodeWithText(BACK_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "поверх открыт другой заказ, затем — «Назад»") {
        val route = ConfirmRoute(orderId = MUG_ORDER_ID, isOpenedFromList = true)
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                runOnIdle { holder.execute(NavigationCommand.Push(route = route)) }
                waitForIdle()
                onNodeWithText(MUG_TEXT).assertExists()
                onNodeWithText(BACK_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(KETTLE_TEXT).assertExists()
                    onNodeWithText(MUG_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    // Как после убийства процесса: маршрут восстановлен, а заказов в памяти уже нет.
    given(name = "открытого заказа больше нет") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                orders.value = emptyList()
                waitForIdle()
                then {
                    onNodeWithText(SESSION_TEXT).assertExists()
                    onNodeWithText(PAY_TEXT).assertDoesNotExist()
                }
            }
        }
    }
})
