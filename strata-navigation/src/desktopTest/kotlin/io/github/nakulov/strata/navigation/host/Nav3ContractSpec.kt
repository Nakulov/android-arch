package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.excludeRecords
import io.mockk.mockk
import io.mockk.verifySequence

// Контракт Navigation 3, на который опирается StrataNavHost: файла кода у спеки нет — она ловит смену поведения
// библиотеки при обновлении (отклонение от KT-TEST-1, план #5).
@OptIn(ExperimentalTestApi::class)
class Nav3ContractSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Compose сравнивает параметр `events` через equals, мок записывает этот вызов — его исключаем в каждой проверке.
    val events = mockk<ContractEvents>(relaxUnitFun = true)

    given(name = "ViewModel снятой записи очищается после анимации выхода") {
        excludeRecords {
            events.equals(any())
            events.onCreated(any())
            events.onEntered(any())
            events.onExited(any())
        }
        `when` {
            runComposeUiTest {
                val backStack = mutableStateListOf(makeFirstKey(), makeSecondKey())
                setContent { ContractHost(backStack, events) }
                mainClock.autoAdvance = false
                backStack.removeLast()
                mainClock.advanceTimeByFrame()
                events.onMarker(ANIMATION_STARTED)
                mainClock.autoAdvance = true
                waitForIdle()
            }
            then {
                verifySequence {
                    events.onMarker(ANIMATION_STARTED)
                    events.onCleared(SECOND_NAME)
                }
            }
        }
    }
    given(name = "две записи с равным ключом и разным contentKey") {
        excludeRecords {
            events.equals(any())
            events.onEntered(any())
            events.onExited(any())
            events.onCleared(any())
        }
        `when` {
            runComposeUiTest {
                val backStack = mutableStateListOf(makeItemKey(id = FIRST_ITEM_ID))
                setContent { ContractHost(backStack, events) }
                backStack.add(makeItemKey(id = SECOND_ITEM_ID))
                waitForIdle()
            }
            then {
                verifySequence {
                    events.onCreated(ITEM_NAME)
                    events.onCreated(ITEM_NAME)
                }
            }
        }
    }
    given(name = "переход вперёд: новая запись входит до выхода старой") {
        excludeRecords {
            events.equals(any())
            events.onCreated(any())
            events.onCleared(any())
        }
        `when` {
            runComposeUiTest {
                val backStack = mutableStateListOf(makeFirstKey())
                setContent { ContractHost(backStack, events) }
                backStack.add(makeSecondKey())
                waitForIdle()
                events.onMarker(TRANSITION_SETTLED)
            }
            then {
                verifySequence {
                    events.onEntered(FIRST_NAME)
                    events.onEntered(SECOND_NAME)
                    events.onExited(FIRST_NAME)
                    events.onMarker(TRANSITION_SETTLED)
                    // Снятие композиции в конце runComposeUiTest выводит верхнюю запись.
                    events.onExited(SECOND_NAME)
                }
            }
        }
    }
    given(name = "rememberSaveable записи под верхней") {
        `when` {
            runComposeUiTest {
                val backStack = mutableStateListOf(makeFirstKey())
                setContent { ContractHost(backStack, events) }
                onNodeWithText(FIRST_INITIAL).performClick()
                backStack.add(makeSecondKey())
                waitForIdle()
                backStack.removeLast()
                waitForIdle()
                then {
                    onNodeWithText(FIRST_COUNTED).assertExists()
                }
            }
        }
    }
    given(name = "диалог поверх диалога над экраном") {
        `when` {
            runComposeUiTest {
                val backStack = mutableStateListOf(
                    makeFirstKey(),
                    makeDialogKey(id = FIRST_DIALOG_ID),
                    makeDialogKey(id = SECOND_DIALOG_ID),
                )
                setContent { ContractHost(backStack, events) }
                waitForIdle()
                then {
                    onNodeWithText(FIRST_INITIAL).assertExists()
                    onAllNodesWithText(DIALOG_INITIAL).assertCountEquals(expectedSize = 2)
                }
            }
        }
    }
    given(name = "диалог снят со стека") {
        `when` {
            runComposeUiTest {
                val backStack = mutableStateListOf(makeFirstKey(), makeDialogKey(id = FIRST_DIALOG_ID))
                setContent { ContractHost(backStack, events) }
                backStack.removeLast()
                waitForIdle()
                then {
                    onNodeWithText(DIALOG_INITIAL).assertDoesNotExist()
                }
            }
        }
    }
})
