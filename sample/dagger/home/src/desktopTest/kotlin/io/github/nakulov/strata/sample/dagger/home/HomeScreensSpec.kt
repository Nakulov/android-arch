package io.github.nakulov.strata.sample.dagger.home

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
import io.github.nakulov.strata.navigation.test.process.TestProcess
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.dagger.catalog.api.CatalogContract
import io.github.nakulov.strata.sample.dagger.home.main.router.HomeRoute
import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class HomeScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val catalog = mockk<CatalogContract> {
        every { createRoute(Unit) } returns SectionTestRoute(text = CATALOG_TEXT)
    }
    val orders = mockk<OrdersContract> {
        every { createRoute(Unit) } returns SectionTestRoute(text = ORDERS_TEXT)
    }
    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val holder = testNavigationHolder(
        makeScreens(catalog, orders),
        HomeRoute,
        logger,
    )

    given(name = "магазин открыт") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                waitForIdle()
                then {
                    onNodeWithText(CATALOG_TEXT).assertExists()
                    onNodeWithText(CATALOG_TITLE).assertIsSelected()
                    onNodeWithText(ORDERS_TITLE).assertIsNotSelected()
                }
            }
        }
    }

    given(name = "на панели выбраны «Заказы»") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(ORDERS_TITLE).performClick()
                waitForIdle()
                then {
                    onNodeWithText(ORDERS_TEXT).assertExists()
                    onNodeWithText(CATALOG_TEXT).assertDoesNotExist()
                    onNodeWithText(ORDERS_TITLE).assertIsSelected()
                }
            }
        }
    }

    given(name = "в каталоге открыт товар, «Каталог» выбран повторно") {
        val product = NavigationCommand.Push(route = SectionTestRoute(text = PRODUCT_TEXT))
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                runOnIdle { holder.execute(NavigationCommand.OnChild(command = product)) }
                onNodeWithText(PRODUCT_TEXT).assertExists()
                onNodeWithText(CATALOG_TITLE).performClick()
                waitForIdle()
                then {
                    onNodeWithText(CATALOG_TEXT).assertExists()
                    onNodeWithText(PRODUCT_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "приложение обновили: раздела из сохранённого дерева больше нет") {
        val removed = mockk<OrdersContract> {
            every { createRoute(Unit) } returns SectionTestRoute(text = REMOVED_TEXT)
        }
        var screens = makeScreens(catalog, orders = removed)
        val process = TestProcess()
        `when` {
            runComposeUiTest {
                setContent {
                    process.Content {
                        StrataNavHost(
                            rememberNavigationHolder(
                                screens,
                                HomeRoute,
                                logger,
                            ),
                        )
                    }
                }
                onNodeWithText(ORDERS_TITLE).assertExists()
                runOnIdle {
                    screens = makeScreens(catalog, orders)
                    process.restart()
                }
                waitForIdle()
                then(name = "панель показывает только известные разделы") {
                    onNodeWithText(CATALOG_TITLE).assertIsSelected()
                    onNodeWithText(ORDERS_TITLE).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "в каталоге открыт товар, затем «Заказы» и снова «Каталог»") {
        val product = NavigationCommand.Push(route = SectionTestRoute(text = PRODUCT_TEXT))
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                runOnIdle { holder.execute(NavigationCommand.OnChild(command = product)) }
                onNodeWithText(ORDERS_TITLE).performClick()
                onNodeWithText(CATALOG_TITLE).performClick()
                waitForIdle()
                then {
                    onNodeWithText(PRODUCT_TEXT).assertExists()
                    onNodeWithText(CATALOG_TEXT).assertDoesNotExist()
                }
            }
        }
    }
})
