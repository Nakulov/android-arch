package io.github.nakulov.strata.sample.app.desktop

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.style.BehaviorSpec
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer

private const val OPEN_ITEM = "Открыть элемент 1"
private const val ITEM_TITLE = "Элемент 1"
private const val BACK = "Назад"
private const val OPEN_PICKER = "Выбрать в диалоге"
private const val PICK = "Выбрать 42"
private const val TAKE_RESULT = "Забрать результат"
private const val TAKEN_RESULT = "Результат: DemoResult(id=42)"
private const val ITEM_ID = 1L
private const val PICKED_ID = 42L

@OptIn(ExperimentalTestApi::class)
class DemoAppSpec : BehaviorSpec({
    given(name = "демо навигации") {
        `when` {
            runComposeUiTest {
                setContent { DemoApp() }
                onNodeWithText(OPEN_ITEM).performClick()
                onNodeWithText(BACK).performClick()
                onNodeWithText(OPEN_PICKER).performClick()
                onNodeWithText(PICK).performClick()
                onNodeWithText(TAKE_RESULT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(ITEM_TITLE).assertDoesNotExist()
                    onNodeWithText(PICK).assertDoesNotExist()
                    onNodeWithText(TAKEN_RESULT).assertExists()
                }
            }
        }
    }

    shouldReturnTest(expected = PICKED_ID, options = TestOptions(name = "результат хранит id")) {
        DemoResult(id = PICKED_ID).id
    }

    shouldReturnTest(
        expected = DemoRoute.Item(id = ITEM_ID),
        options = TestOptions(name = "маршрут — круг сериализации"),
    ) {
        val serializer = serializer<DemoRoute>()
        Json.decodeFromString(serializer, Json.encodeToString(serializer, DemoRoute.Item(id = ITEM_ID)))
    }
})
