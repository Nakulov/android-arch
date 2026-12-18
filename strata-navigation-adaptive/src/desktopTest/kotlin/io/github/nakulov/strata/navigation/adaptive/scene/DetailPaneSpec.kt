package io.github.nakulov.strata.navigation.adaptive.scene

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import io.mockk.verifyAll
import io.mockk.verifySequence

@OptIn(ExperimentalTestApi::class)
class DetailPaneSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val events = mockk<PaneEvents>(relaxUnitFun = true)
    val backInput = PaneBackInput()
    // Мок без заглушек: предупреждение держателя об отклонённой команде роняет тест.
    val holder = testNavigationHolder(
        makeTrackedScreens(events),
        PaneTestRoute.Tabs,
        mockk<StrataNavigationLogger>(),
    )

    given(name = "жест «назад» на полпути") {
        holder.execute(makePushLetter(FIRST_LETTER_ID))
        holder.execute(makePushLetter(SECOND_LETTER_ID))
        `when` {
            runComposeUiTest {
                setContent {
                    PaneBackInputEffect(backInput)
                    PaneTestHost(holder, WIDE_WIDTH)
                }
                waitForIdle()
                backInput.swipe(HALF_SWIPE)
                waitForIdle()
                then {
                    onNodeWithText(FIRST_LETTER).assertExists()
                    onNodeWithText(SECOND_LETTER).assertExists()
                    onNodeWithText(SHOWN_SECOND_LETTER).assertExists()
                }
            }
        }
    }

    given(name = "жест «назад» отменён") {
        holder.execute(makePushLetter(FIRST_LETTER_ID))
        `when` {
            runComposeUiTest {
                setContent {
                    PaneBackInputEffect(backInput)
                    PaneTestHost(holder, WIDE_WIDTH)
                }
                waitForIdle()
                backInput.swipe(HALF_SWIPE)
                waitForIdle()
                onNodeWithText(MAIL_PLACEHOLDER).assertExists()
                backInput.cancel()
                waitForIdle()
                then {
                    onNodeWithText(FIRST_LETTER).assertExists()
                    onNodeWithText(MAIL_PLACEHOLDER).assertDoesNotExist()
                    onNodeWithText(SHOWN_FIRST_LETTER).assertExists()
                }
            }
        }
    }

    given(name = "жест «назад» завершён над единственным письмом") {
        holder.execute(makePushLetter(FIRST_LETTER_ID))
        `when` {
            runComposeUiTest {
                setContent {
                    PaneBackInputEffect(backInput)
                    PaneTestHost(holder, WIDE_WIDTH)
                }
                waitForIdle()
                backInput.swipe(HALF_SWIPE)
                waitForIdle()
                backInput.complete()
                waitForIdle()
                then {
                    onNodeWithText(MAIL_PLACEHOLDER).assertExists()
                    onNodeWithText(FIRST_LETTER).assertDoesNotExist()
                    onNodeWithText(SHOWN_MAIL).assertExists()
                    verifySequence {
                        events.onCreated(FIRST_LETTER)
                        events.onCreated(MAIL)
                        events.onCleared(FIRST_LETTER)
                    }
                }
            }
        }
    }

    given(name = "жест «назад» завершён") {
        holder.execute(makePushLetter(FIRST_LETTER_ID))
        holder.execute(makePushLetter(SECOND_LETTER_ID))
        `when` {
            runComposeUiTest {
                setContent {
                    PaneBackInputEffect(backInput)
                    PaneTestHost(holder, WIDE_WIDTH)
                }
                waitForIdle()
                backInput.swipe(HALF_SWIPE)
                waitForIdle()
                backInput.complete()
                waitForIdle()
                then {
                    onNodeWithText(FIRST_LETTER).assertExists()
                    onNodeWithText(SECOND_LETTER).assertDoesNotExist()
                    onNodeWithText(SHOWN_FIRST_LETTER).assertExists()
                }
            }
        }
    }

    given(name = "письмо сменилось — началась анимация") {
        `when` {
            runComposeUiTest {
                setContent { PaneTestHost(holder, WIDE_WIDTH) }
                waitForIdle()
                holder.execute(makePushLetter(FIRST_LETTER_ID))
                waitForIdle()
                mainClock.autoAdvance = false
                holder.execute(makeReplaceLetter(SECOND_LETTER_ID))
                mainClock.advanceTimeBy(PANE_START_MILLIS)
                then {
                    onNodeWithText(FIRST_LETTER).assertExists()
                    onNodeWithText(SECOND_LETTER).assertExists()
                    verifySequence {
                        events.onCreated(MAIL)
                        events.onCreated(FIRST_LETTER)
                        events.onCreated(SECOND_LETTER)
                    }
                }
            }
        }
    }

    given(name = "окно сузили и расширили при открытом письме") {
        val windowWidth = mutableIntStateOf(WIDE_WIDTH)
        `when` {
            runComposeUiTest {
                setContent { PaneTestHost(holder, windowWidth.value) }
                waitForIdle()
                holder.execute(makePushLetter(FIRST_LETTER_ID))
                waitForIdle()
                windowWidth.value = NARROW_WIDTH
                waitForIdle()
                windowWidth.value = WIDE_WIDTH
                waitForIdle()
                then {
                    verifySequence {
                        events.onCreated(MAIL)
                        events.onCreated(FIRST_LETTER)
                    }
                }
            }
        }
    }

    given(name = "быстрые тапы по письмам") {
        `when` {
            runComposeUiTest {
                setContent { PaneTestHost(holder, WIDE_WIDTH) }
                waitForIdle()
                holder.execute(makePushLetter(FIRST_LETTER_ID))
                waitForIdle()
                mainClock.autoAdvance = false
                holder.execute(makeReplaceLetter(SECOND_LETTER_ID))
                mainClock.advanceTimeBy(PANE_START_MILLIS)
                holder.execute(makeReplaceLetter(THIRD_LETTER_ID))
                mainClock.autoAdvance = true
                waitForIdle()
                then {
                    onNodeWithText(THIRD_LETTER).assertExists()
                    // Отступление от KT-KIT-4: ушедшие письма Compose закрывает в любом порядке.
                    verifyAll {
                        events.onCreated(MAIL)
                        events.onCreated(FIRST_LETTER)
                        events.onCreated(SECOND_LETTER)
                        events.onCreated(THIRD_LETTER)
                        events.onCleared(FIRST_LETTER)
                        events.onCleared(SECOND_LETTER)
                    }
                }
            }
        }
    }
})
