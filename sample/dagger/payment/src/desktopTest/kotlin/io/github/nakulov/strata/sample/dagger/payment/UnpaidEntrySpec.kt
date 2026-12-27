package io.github.nakulov.strata.sample.dagger.payment

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.payment.main.router.UnpaidRoute
import io.github.nakulov.strata.sample.dagger.payment.session.PaymentSession
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class UnpaidEntrySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val orders = MutableStateFlow(listOf(makePaidMugOrder(), makeKettleOrder()))
    val storage = mockk<OrderStorage> {
        every { observeOrders() } returns orders
    }
    val session = mockk<PaymentSession> {
        every { id } returns 7
    }
    val component = DaggerPaymentTestComponent.factory()
        .create(storage, session)
    // Мок без заглушек: предупреждение держателя роняет тест.
    val holder = testNavigationHolder(
        Screens(component.screens()),
        UnpaidRoute,
        mockk<StrataNavigationLogger>(),
    )

    given(name = "один из двух заказов уже оплачен") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                waitForIdle()
                then {
                    onNodeWithText(SESSION_TEXT).assertExists()
                    onNodeWithText(KETTLE_TEXT).assertExists()
                    onNodeWithText(MUG_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "заказ выбран") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(KETTLE_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(SESSION_TEXT).assertExists()
                    onNodeWithText(PAY_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "последний неоплаченный заказ оплачен") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                orders.value = listOf(makePaidMugOrder(), makeKettleOrder(isPaid = true))
                waitForIdle()
                then {
                    onNodeWithText(NO_ORDERS_TEXT).assertExists()
                    onNodeWithText(KETTLE_TEXT).assertDoesNotExist()
                }
            }
        }
    }
})
