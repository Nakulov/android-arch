package io.github.nakulov.strata.sample.dagger.orders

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
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.github.nakulov.strata.sample.dagger.orders.main.router.OrdersRoute
import io.github.nakulov.strata.sample.dagger.payment.api.PaymentOpener
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class OrdersScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val storage = mockk<OrderStorage>()
    val opener = mockk<PaymentOpener> {
        justRun { open(any(), any()) }
    }
    val component = DaggerOrdersTestComponent.factory()
        .create(storage, opener)
    // Мок без заглушек: предупреждение держателя роняет тест.
    val holder = testNavigationHolder(
        Screens(component.screens()),
        OrdersRoute,
        mockk<StrataNavigationLogger>(),
    )

    given(name = "в хранилище два заказа") {
        every { storage.observeOrders() } returns flowOf(makeTwoOrders())
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                waitForIdle()
                then {
                    onNodeWithText(KETTLE_ORDER_TEXT).assertExists()
                    onNodeWithText(MUG_ORDER_TEXT).assertExists()
                    onNodeWithText(NO_ORDERS_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    // Кнопка в списке одна: второй заказ уже оплачен.
    given(name = "нажато «Оплатить»") {
        every { storage.observeOrders() } returns flowOf(makeTwoOrders())
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(PAY_TEXT).performClick()
                waitForIdle()
                then {
                    verifySequence { opener.open(any(), KETTLE_ORDER_ID) }
                }
            }
        }
    }

    given(name = "заказов ещё не было") {
        every { storage.observeOrders() } returns flowOf(emptyList())
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                waitForIdle()
                then {
                    onNodeWithText(NO_ORDERS_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "заказы оформлены, пока история открыта") {
        val orders = MutableStateFlow<List<OrderModel>>(emptyList())
        every { storage.observeOrders() } returns orders
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                waitForIdle()
                orders.value = makeTwoOrders()
                waitForIdle()
                then {
                    onNodeWithText(MUG_ORDER_TEXT).assertExists()
                    onNodeWithText(NO_ORDERS_TEXT).assertDoesNotExist()
                }
            }
        }
    }
})
