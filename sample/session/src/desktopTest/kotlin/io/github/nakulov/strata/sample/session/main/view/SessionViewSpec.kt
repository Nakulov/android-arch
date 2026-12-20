package io.github.nakulov.strata.sample.session.main.view

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.session.createSessionScreens
import io.github.nakulov.strata.sample.session.login.router.LoginRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.excludeRecords
import io.mockk.mockk
import io.mockk.verify
import io.mockk.verifySequence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class SessionViewSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен экрану входа под панелью; на десктопе его нет — подмена до теста, как в CounterScreenSpec.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val actions = mockk<SessionActions>(relaxUnitFun = true)
    // Действия — параметр composable: Compose сравнивает их equals, это не вызов действия.
    excludeRecords { actions.equals(any()) }
    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val holder = testNavigationHolder(
        Screens(createSessionScreens()),
        LoginRoute,
        logger,
    )
    val view = SessionView(holder, sceneStrategiesSupplier = { emptyList() })

    given(name = "вход не выполнен, нажато «Войти»") {
        `when` {
            runComposeUiTest {
                setContent { view.Content(makeSignedOutViewState(), actions) }
                onNodeWithText(SIGN_IN_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(SIGN_OUT_TEXT).assertDoesNotExist()
                    onNodeWithText(CREATED_ENTRY).assertExists()
                    onNodeWithText(LOGIN_TITLE_TEXT).assertExists()
                    verifySequence { actions.signIn() }
                }
            }
        }
    }

    given(name = "вход выполнен, нажато «Выйти»") {
        `when` {
            runComposeUiTest {
                setContent { view.Content(makeSignedInViewState(), actions) }
                onNodeWithText(SIGN_OUT_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(SIGN_IN_TEXT).assertDoesNotExist()
                    verifySequence { actions.signOut() }
                }
            }
        }
    }

    given(name = "нажаты «Показать ошибку» и «Оплатить заказ»") {
        `when` {
            runComposeUiTest {
                setContent { view.Content(makeSignedInViewState(), actions) }
                onNodeWithText(SHOW_ERROR_TEXT).performClick()
                onNodeWithText(PAY_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(DISMISS_ERROR_TEXT).assertDoesNotExist()
                    verifySequence {
                        actions.showError()
                        actions.pay()
                    }
                }
            }
        }
    }

    given(name = "попап ошибки закрыт кнопкой") {
        `when` {
            runComposeUiTest {
                setContent { view.Content(makeErrorViewState(), actions) }
                onNodeWithText(DISMISS_ERROR_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(ERROR_TEXT).assertExists()
                    onNodeWithText(LOGIN_TITLE_TEXT).assertExists()
                    verifySequence { actions.dismissError() }
                }
            }
        }
    }

    given(name = "касание по тексту попапа ошибки") {
        `when` {
            runComposeUiTest {
                setContent { view.Content(makeErrorViewState(), actions) }
                // Без объединения узлов: касание в центр самого текста, а не всей колонки попапа.
                onNodeWithText(ERROR_TEXT, useUnmergedTree = true).performClick()
                waitForIdle()
                then {
                    onNodeWithText(ERROR_TEXT).assertExists()
                    verify(exactly = 0) { actions.dismissError() }
                }
            }
        }
    }

    given(name = "попап ошибки закрыт касанием вне него") {
        `when` {
            runComposeUiTest {
                setContent { view.Content(makeErrorViewState(), actions) }
                onRoot().performTouchInput { click(position = Offset.Zero) }
                waitForIdle()
                then {
                    verifySequence { actions.dismissError() }
                }
            }
        }
    }
})
