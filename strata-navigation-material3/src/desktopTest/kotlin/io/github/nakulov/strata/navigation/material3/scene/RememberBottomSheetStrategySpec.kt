package io.github.nakulov.strata.navigation.material3.scene

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.material3.presentation.BottomSheetPresentation
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk

@OptIn(ExperimentalTestApi::class)
class RememberBottomSheetStrategySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val backInput = SheetBackInput()
    val gestures = SheetGestures(backInput)
    // Мок без заглушек: предупреждение держателя об отклонённой команде роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val holder = testNavigationHolder(
        makeSheetScreens(BottomSheetPresentation()),
        SheetTestRoute.Home,
        logger,
    )

    withGivens(
        nameFn = { case -> "sheet закрыт: ${case.arg1}" },
        case(arg1 = "назад", arg2 = { test: ComposeUiTest -> gestures.back(test) }),
        case(arg1 = "касание мимо", arg2 = { test: ComposeUiTest -> gestures.clickOutside(test) }),
        case(arg1 = "свайп", arg2 = { test: ComposeUiTest -> gestures.swipe(test) }),
    ) { _, dismissConsumer ->
        `when` {
            runComposeUiTest {
                setContent { SheetTestHost(holder, backInput) }
                onNodeWithText(HOME_LABEL).performClick()
                onNodeWithText(UNDER_LABEL).performClick()
                waitForIdle()
                dismissConsumer(this)
                waitForIdle()
                onNodeWithText(UNDER_NO_RESULT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(SHEET_LABEL).assertDoesNotExist()
                    onNodeWithText(UNDER_NO_RESULT).assertExists()
                }
            }
        }
    }

    withGivens(
        nameFn = { case -> "закрытие запрещено: ${case.arg1}" },
        case(
            arg1 = "назад",
            arg2 = BottomSheetPresentation(isDismissibleOnBack = false),
            arg3 = { test: ComposeUiTest -> gestures.back(test) },
        ),
        case(
            arg1 = "касание мимо",
            arg2 = BottomSheetPresentation(isDismissibleOnClickOutside = false),
            arg3 = { test: ComposeUiTest -> gestures.clickOutside(test) },
        ),
        case(
            arg1 = "свайп",
            arg2 = BottomSheetPresentation(isDismissibleOnSwipe = false),
            arg3 = { test: ComposeUiTest -> gestures.swipe(test) },
        ),
    ) { _, presentation, dismissConsumer ->
        val strictHolder = testNavigationHolder(
            makeSheetScreens(presentation),
            SheetTestRoute.Home,
            logger,
        )
        `when` {
            runComposeUiTest {
                setContent { SheetTestHost(strictHolder, backInput) }
                onNodeWithText(HOME_LABEL).performClick()
                onNodeWithText(UNDER_LABEL).performClick()
                waitForIdle()
                dismissConsumer(this)
                waitForIdle()
                then {
                    onNodeWithText(SHEET_LABEL).assertExists()
                }
            }
        }
    }

    given(name = "экран sheet закрылся с результатом") {
        `when` {
            runComposeUiTest {
                setContent { SheetTestHost(holder, backInput) }
                onNodeWithText(HOME_LABEL).performClick()
                onNodeWithText(UNDER_LABEL).performClick()
                onNodeWithText(SHEET_LABEL).performClick()
                waitForIdle()
                onNodeWithText(UNDER_NO_RESULT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(SHEET_LABEL).assertDoesNotExist()
                    onNodeWithText(UNDER_RESULT).assertExists()
                }
            }
        }
    }

    given(name = "запись снята, пока sheet уезжает после касания мимо") {
        `when` {
            runComposeUiTest {
                setContent { SheetTestHost(holder, backInput) }
                onNodeWithText(HOME_LABEL).performClick()
                onNodeWithText(UNDER_LABEL).performClick()
                waitForIdle()
                mainClock.autoAdvance = false
                gestures.clickOutside(this)
                mainClock.advanceTimeBy(SHEET_HALF_HIDE_MILLIS)
                holder.execute(NavigationCommand.Pop())
                mainClock.autoAdvance = true
                waitForIdle()
                then {
                    onNodeWithText(SHEET_LABEL).assertDoesNotExist()
                    onNodeWithText(UNDER_LABEL).assertExists()
                }
            }
        }
    }

    given(name = "над уезжающим sheet открылся диалог") {
        val coveredHolder = testNavigationHolder(
            makeSheetScreens(BottomSheetPresentation()),
            SheetTestRoute.Home,
            mockk<StrataNavigationLogger>(relaxUnitFun = true),
        )
        `when` {
            runComposeUiTest {
                setContent { SheetTestHost(coveredHolder, backInput) }
                onNodeWithText(HOME_LABEL).performClick()
                onNodeWithText(UNDER_LABEL).performClick()
                waitForIdle()
                mainClock.autoAdvance = false
                gestures.clickOutside(this)
                mainClock.advanceTimeBy(SHEET_HALF_HIDE_MILLIS)
                coveredHolder.execute(NavigationCommand.Push(route = SheetTestRoute.Dialog))
                mainClock.autoAdvance = true
                waitForIdle()
                onNodeWithText(DIALOG_LABEL).performClick()
                waitForIdle()
                onNodeWithText(SHEET_LABEL).performClick()
                waitForIdle()
                onNodeWithText(UNDER_NO_RESULT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(UNDER_RESULT).assertExists()
                }
            }
        }
    }

    given(name = "«назад» на sheet поверх другого sheet") {
        `when` {
            runComposeUiTest {
                setContent { SheetTestHost(holder, backInput) }
                onNodeWithText(HOME_LABEL).performClick()
                onNodeWithText(UNDER_LABEL).performClick()
                waitForIdle()
                holder.execute(NavigationCommand.Push(route = SheetTestRoute.UpperSheet))
                waitForIdle()
                onNodeWithText(UPPER_LABEL).assertExists()
                gestures.back(this)
                waitForIdle()
                then {
                    onNodeWithText(UPPER_LABEL).assertDoesNotExist()
                    onNodeWithText(SHEET_LABEL).assertExists()
                }
            }
        }
    }

    given(name = "sheet — единственная запись стека") {
        val rootHolder = testNavigationHolder(
            makeSheetScreens(BottomSheetPresentation()),
            SheetTestRoute.Sheet,
            logger,
        )
        `when` {
            runComposeUiTest {
                setContent { SheetTestHost(rootHolder, backInput) }
                waitForIdle()
                then {
                    onNodeWithText(SHEET_LABEL).assertExists()
                }
            }
        }
    }
})
