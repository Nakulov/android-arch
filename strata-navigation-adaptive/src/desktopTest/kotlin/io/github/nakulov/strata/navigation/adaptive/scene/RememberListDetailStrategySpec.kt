package io.github.nakulov.strata.navigation.adaptive.scene

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk

@OptIn(ExperimentalTestApi::class)
class RememberListDetailStrategySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение держателя об отклонённой команде роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val holder = testNavigationHolder(
        makePaneScreens(),
        PaneTestRoute.Mail,
        logger,
    )
    val tabsHolder = testNavigationHolder(
        makePaneScreens(),
        PaneTestRoute.Tabs,
        logger,
    )

    withGivens(
        nameFn = { case -> "ширина окна ${case.arg1}, письмо открыто: списков на экране ${case.arg2}" },
        case(arg1 = NARROW_WIDTH, arg2 = 0),
        case(arg1 = WIDE_WIDTH, arg2 = 1),
        case(arg1 = LARGE_WIDTH, arg2 = 1),
    ) { windowWidth, listCount ->
        holder.execute(makeOpenLetter())
        `when` {
            runComposeUiTest {
                setContent { PaneTestHost(holder, windowWidth) }
                waitForIdle()
                then {
                    onAllNodesWithText(MAIL).assertCountEquals(listCount)
                    onNodeWithText(LETTER).assertExists()
                }
            }
        }
    }

    withGivens(
        nameFn = { case -> "ширина окна ${case.arg1}, письмо не открыто: заглушек на экране ${case.arg2}" },
        case(arg1 = NARROW_WIDTH, arg2 = 0),
        case(arg1 = WIDE_WIDTH, arg2 = 1),
    ) { windowWidth, placeholderCount ->
        `when` {
            runComposeUiTest {
                setContent { PaneTestHost(holder, windowWidth) }
                waitForIdle()
                then {
                    onNodeWithText(MAIL).assertExists()
                    onAllNodesWithText(MAIL_PLACEHOLDER).assertCountEquals(placeholderCount)
                }
            }
        }
    }

    withGivens(
        nameFn = { case -> "«назад» снимает по одной записи: ${case.arg1}" },
        case(
            arg1 = "корень",
            arg2 = holder,
            arg3 = makeOpenLetterAndSettings(),
            arg4 = MAIL_PLACEHOLDER,
        ),
        case(
            arg1 = "нестартовая вкладка",
            arg2 = tabsHolder,
            arg3 = makeOpenLetterAndSettingsInArchive(),
            arg4 = ARCHIVE_PLACEHOLDER,
        ),
    ) { _, caseHolder, command, placeholder ->
        caseHolder.execute(command)
        `when` {
            runComposeUiTest {
                setContent { PaneTestHost(caseHolder, WIDE_WIDTH) }
                waitForIdle()
                onNodeWithText(SETTINGS).assertExists()
                caseHolder.back()
                waitForIdle()
                onNodeWithText(LETTER).assertExists()
                caseHolder.back()
                waitForIdle()
                then {
                    onNodeWithText(placeholder).assertExists()
                    onNodeWithText(LETTER).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "письмо открыто в корне над вкладками") {
        tabsHolder.execute(makeOpenLetter())
        `when` {
            runComposeUiTest {
                setContent { PaneTestHost(tabsHolder, WIDE_WIDTH) }
                waitForIdle()
                then {
                    onNodeWithText(LETTER).assertExists()
                    onNodeWithText(MAIL).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "sheet над парой") {
        holder.execute(makeOpenLetter())
        holder.execute(makeOpenSheet())
        `when` {
            runComposeUiTest {
                setContent { PaneTestHost(holder, WIDE_WIDTH) }
                waitForIdle()
                then {
                    onNodeWithText(SHEET).assertExists()
                    onNodeWithText(MAIL).assertExists()
                    onNodeWithText(LETTER).assertExists()
                }
            }
        }
    }

    given(name = "окно сузили и расширили при открытом письме") {
        holder.execute(makeOpenLetter())
        val windowWidth = mutableIntStateOf(WIDE_WIDTH)
        `when` {
            runComposeUiTest {
                setContent { PaneTestHost(holder, windowWidth.value) }
                onNodeWithTag(MAIL).performTextInput(TYPED)
                onNodeWithTag(LETTER).performTextInput(TYPED)
                waitForIdle()
                mainClock.autoAdvance = false
                windowWidth.value = NARROW_WIDTH
                mainClock.advanceTimeBy(PANE_START_MILLIS)
                onNodeWithText(MAIL).assertDoesNotExist()
                onNodeWithTag(LETTER).assertTextEquals(TYPED)
                mainClock.autoAdvance = true
                windowWidth.value = WIDE_WIDTH
                waitForIdle()
                then {
                    onNodeWithTag(MAIL).assertTextEquals(TYPED)
                    onNodeWithTag(LETTER).assertTextEquals(TYPED)
                }
            }
        }
    }
})
