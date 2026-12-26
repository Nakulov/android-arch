package io.github.nakulov.strata.sample.dagger.checkout

import androidx.compose.material3.Text
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.navigation.test.process.TestProcess
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutRoute
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class CheckoutScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val products = mockk<ProductStorage> {
        every { getProduct(KETTLE_ID) } returns makeKettle()
    }
    val orders = mockk<OrderStorage> {
        justRun { addOrder(any()) }
    }
    val component = DaggerCheckoutTestComponent.factory()
        .create(products, orders)
    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val screens = Screens(component.screens() + screen<HostTestRoute> { _ -> Text(text = HOST_TEXT) })
    val holder = testNavigationHolder(
        screens,
        HostTestRoute,
        logger,
    )
    val checkoutRoute = CheckoutRoute(productId = KETTLE_ID, quantity = 3)
    val openCheckout = NavigationCommand.Push(route = checkoutRoute)

    given(name = "оформление открыто") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                runOnIdle { holder.execute(openCheckout) }
                waitForIdle()
                then {
                    onNodeWithText(CHECKOUT_TITLE).assertExists()
                    onNodeWithText(PICKUP_TEXT).assertIsSelected()
                    onNodeWithText(COURIER_TEXT).assertIsNotSelected()
                }
            }
        }
    }

    given(name = "«Отмена» на первом шаге") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                runOnIdle { holder.execute(openCheckout) }
                onNodeWithText(CLOSE_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(CHECKOUT_TITLE).assertDoesNotExist()
                    onNodeWithText(HOST_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "выбран курьер, «Дальше» и «Назад»") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                runOnIdle { holder.execute(openCheckout) }
                onNodeWithText(COURIER_TEXT).performClick()
                onNodeWithText(NEXT_TEXT).performClick()
                waitForIdle()
                onNodeWithText(REVIEW_COURIER_TEXT).assertExists()
                onNodeWithText(BACK_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(COURIER_TEXT).assertIsSelected()
                    onNodeWithText(PICKUP_TEXT).assertIsNotSelected()
                }
            }
        }
    }

    given(name = "выбран курьер, заказ оформлен") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                runOnIdle { holder.execute(openCheckout) }
                onNodeWithText(COURIER_TEXT).performClick()
                onNodeWithText(NEXT_TEXT).performClick()
                onNodeWithText(ORDER_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(HOST_TEXT).assertExists()
                    onNodeWithText(CHECKOUT_TITLE).assertDoesNotExist()
                    verifySequence { orders.addOrder(makeKettleOrder()) }
                }
            }
        }
    }

    given(name = "процесс убит и восстановлен на втором шаге") {
        val process = TestProcess()
        `when` {
            runComposeUiTest {
                setContent {
                    process.Content {
                        StrataNavHost(
                            rememberNavigationHolder(
                                screens,
                                checkoutRoute,
                                logger,
                            ),
                        )
                    }
                }
                onNodeWithText(COURIER_TEXT).performClick()
                onNodeWithText(NEXT_TEXT).performClick()
                runOnIdle { process.restart() }
                waitForIdle()
                then {
                    onNodeWithText(CHECKOUT_TITLE).assertExists()
                    onNodeWithText(REVIEW_COURIER_TEXT).assertExists()
                }
            }
        }
    }
})
