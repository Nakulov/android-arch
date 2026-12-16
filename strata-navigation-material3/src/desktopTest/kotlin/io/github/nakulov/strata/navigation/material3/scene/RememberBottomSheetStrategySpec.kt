package io.github.nakulov.strata.navigation.material3.scene

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onParent
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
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
import io.kotest.matchers.shouldBe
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
                gestures.open(this, holder)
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
                gestures.open(this, strictHolder)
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
                gestures.open(this, holder)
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
                gestures.open(this, holder)
                gestures.startClickOutside(this)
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
                gestures.open(this, coveredHolder)
                gestures.startClickOutside(this)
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

    given(name = "«назад» на развёрнутом sheet с промежуточной высотой") {
        val tallHolder = testNavigationHolder(
            makeSheetScreens(BottomSheetPresentation(hasPartialHeight = true), SHEET_TALL_HEIGHT),
            SheetTestRoute.Home,
            logger,
        )
        `when` {
            runComposeUiTest {
                gestures.open(this, tallHolder)
                gestures.expand(this)
                waitForIdle()
                gestures.back(this)
                waitForIdle()
                onNodeWithText(SHEET_LABEL).assertExists()
                gestures.back(this)
                waitForIdle()
                then {
                    onNodeWithText(SHEET_LABEL).assertDoesNotExist()
                    onNodeWithText(UNDER_LABEL).assertExists()
                }
            }
        }
    }

    given(name = "оформление приложения сменилось при открытом sheet") {
        val handleText = mutableStateOf(SHEET_HANDLE)
        `when` {
            runComposeUiTest {
                gestures.open(this, holder) { SheetTestHost(holder, backInput, handleText.value) }
                handleText.value = SHEET_NEW_HANDLE
                waitForIdle()
                then {
                    onNodeWithText(SHEET_HANDLE).assertDoesNotExist()
                    onNodeWithText(SHEET_NEW_HANDLE).assertExists()
                }
            }
        }
    }

    given(name = "свайп запрещён — полоски нет") {
        val strictHolder = testNavigationHolder(
            makeSheetScreens(BottomSheetPresentation(isDismissibleOnSwipe = false)),
            SheetTestRoute.Home,
            logger,
        )
        `when` {
            runComposeUiTest {
                gestures.open(this, strictHolder)
                then {
                    onNodeWithText(SHEET_LABEL).assertExists()
                    onNodeWithText(SHEET_HANDLE).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "«назад» на sheet поверх другого sheet") {
        `when` {
            runComposeUiTest {
                gestures.open(this, holder)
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

    given(name = "запись снята, пока пользователь держит sheet") {
        `when` {
            runComposeUiTest {
                gestures.open(this, holder)
                gestures.hold(this)
                holder.execute(NavigationCommand.Pop())
                waitForIdle()
                then {
                    onNodeWithText(SHEET_LABEL).assertDoesNotExist()
                    onNodeWithText(UNDER_LABEL).assertExists()
                }
            }
        }
    }

    given(name = "оформление приложения задано") {
        `when` {
            runComposeUiTest {
                gestures.open(this, holder) {
                    SheetTestHost(
                        holder = holder,
                        backInput = backInput,
                        shape = RectangleShape,
                        containerColor = makeSheetColor(),
                        maxWidth = SHEET_TEST_MAX_WIDTH.dp,
                    )
                }
                val sheet = onNodeWithText(SHEET_LABEL).onParent()
                val sheetPixels = sheet.captureToImage().toPixelMap()
                then {
                    sheet.assertWidthIsEqualTo(SHEET_TEST_MAX_WIDTH.dp)
                    sheetPixels[0, 0] shouldBe makeSheetColor()
                    sheetPixels[SHEET_EMPTY_PIXEL, SHEET_EMPTY_PIXEL] shouldBe makeSheetColor()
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
