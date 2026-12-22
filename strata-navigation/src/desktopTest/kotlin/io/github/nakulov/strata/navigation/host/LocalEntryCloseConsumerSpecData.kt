package io.github.nakulov.strata.navigation.host

import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.navigation.ITEM_KEY
import io.github.nakulov.strata.navigation.TestResult
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.LocalEntryCloseConsumer
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackEntry

const val CLOSE_HOME_TEXT = "Главный"
const val CLOSE_PICKER_TEXT = "Ответить"
const val NO_CLOSE_CONSUMER_MESSAGE =
    "Нет LocalEntryCloseConsumer: закрытие записи даёт StrataNavHost — экран вызван вне хоста"

// Выбор — диалог: касание закрывает его запись ответом, как это делает чужая Activity.
fun makeCloseScreens(): Screens {
    return Screens(
        setOf(
            screen<TestRoute.Home> { _ -> BasicText(text = CLOSE_HOME_TEXT) },
            screen<TestRoute.Picker, TestResult>(presentation = DialogPresentation()) { _ ->
                val closeConsumer = LocalEntryCloseConsumer.current
                BasicText(
                    text = CLOSE_PICKER_TEXT,
                    modifier = Modifier.clickable { closeConsumer(makeClosePickedResult()) },
                )
            },
        ),
    )
}

fun makeClosePickedResult(): TestResult {
    return TestResult.Picked(id = ITEM_KEY)
}

// Выбор открыт командой держателя: ответ снял его запись и ждёт хоста.
fun makeCloseAnsweredState(homeEntryId: String): NavigationState {
    return NavigationState(
        root = listOf(StackEntry(id = homeEntryId, route = TestRoute.Home)),
        hostResult = makeClosePickedResult(),
    )
}
