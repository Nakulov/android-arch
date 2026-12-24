package io.github.nakulov.strata.sample.dagger.catalog

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.test.process.TestProcess
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRoute
import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductRoute
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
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
class CatalogScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val products = mockk<ProductStorage> {
        every { getProducts() } returns makeProducts()
        every { getProduct(MUG_ID) } returns makeMug()
    }
    val orders = mockk<OrderStorage> {
        justRun { addOrder(any()) }
    }
    // Экрана заказов в этом модуле нет: контракт теста ведёт на карточку, по ней виден переход.
    val contract = mockk<OrdersContract> {
        every { createRoute(Unit) } returns ProductRoute(id = MUG_ID)
    }
    val component = DaggerCatalogTestComponent.factory()
        .create(
            products,
            orders,
            contract,
        )
    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val holder = testNavigationHolder(
        Screens(component.screens()),
        CatalogRoute,
        logger,
    )

    given(name = "каталог открыт") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                waitForIdle()
                then {
                    onNodeWithText(KETTLE_NAME).assertExists()
                    onNodeWithText(MUG_NAME).assertExists()
                }
            }
        }
    }

    given(name = "товар нажат в каталоге") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(MUG_NAME).performClick()
                waitForIdle()
                then {
                    onNodeWithText(MUG_DESCRIPTION).assertExists()
                    onNodeWithText(KETTLE_NAME).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "«Заказы» нажаты в каталоге") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(ORDERS_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(MUG_DESCRIPTION).assertExists()
                }
            }
        }
    }

    given(name = "количество меняли на карточке") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(MUG_NAME).performClick()
                waitForIdle()
                onNodeWithText(DECREASE_TEXT).assertIsNotEnabled()
                onNodeWithText(INCREASE_TEXT).performClick()
                onNodeWithText(INCREASE_TEXT).performClick()
                onNodeWithText(DECREASE_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(text = "2").assertExists()
                    onNodeWithText(DECREASE_TEXT).assertIsEnabled()
                }
            }
        }
    }

    given(name = "количество выбрано на карточке, затем процесс убит и восстановлен") {
        val process = TestProcess()
        `when` {
            runComposeUiTest {
                setContent {
                    process.Content {
                        StrataNavHost(
                            rememberNavigationHolder(
                                Screens(component.screens()),
                                CatalogRoute,
                                logger,
                            ),
                        )
                    }
                }
                onNodeWithText(MUG_NAME).performClick()
                waitForIdle()
                onNodeWithText(INCREASE_TEXT).performClick()
                onNodeWithText(INCREASE_TEXT).performClick()
                runOnIdle { process.restart() }
                waitForIdle()
                then {
                    onNodeWithText(MUG_DESCRIPTION).assertExists()
                    onNodeWithText(text = "3").assertExists()
                }
            }
        }
    }

    given(name = "товар заказан на карточке") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(MUG_NAME).performClick()
                waitForIdle()
                onNodeWithText(ORDER_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(ORDERED_TEXT).assertExists()
                    onNodeWithText(MUG_DESCRIPTION).assertExists()
                    verifySequence { orders.addOrder(makeMugOrder()) }
                }
            }
        }
    }

    given(name = "«Назад» нажато на карточке") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(MUG_NAME).performClick()
                waitForIdle()
                onNodeWithText(BACK_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(MUG_DESCRIPTION).assertDoesNotExist()
                    onNodeWithText(KETTLE_NAME).assertExists()
                }
            }
        }
    }
})
