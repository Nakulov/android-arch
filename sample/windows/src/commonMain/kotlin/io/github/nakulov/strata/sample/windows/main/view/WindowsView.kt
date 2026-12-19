package io.github.nakulov.strata.sample.windows.main.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.windows.main.view.model.WindowsViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val SCREEN_PADDING = 16
private const val TITLE = "Окна и Esc"
private const val SHOW_DIALOG = "Показать диалог"
private const val OPEN_PAGE = "Открыть страницу"
private const val OPEN_WINDOW = "Новое окно"

internal class WindowsView : StrataView<WindowsViewState, NoEvents, WindowsActions>() {

    @Composable
    override fun Content(state: WindowsViewState, actions: WindowsActions) {
        // Текст и курсор ведёт само поле: state берётся один раз, в первом кадре. Текст, вернувшийся из фичи, отстаёт
        // от быстрого ввода и сбивал бы курсор.
        var input by remember {
            mutableStateOf(
                value = TextFieldValue(text = state.text, selection = TextRange(index = state.text.length)),
            )
        }
        Column(
            modifier = Modifier.background(Color.White)
                .padding(all = SCREEN_PADDING.dp),
        ) {
            BasicText(text = TITLE)
            BasicTextField(
                value = input,
                onValueChange = { value ->
                    input = value
                    actions.changeText(value.text)
                },
            )
            BasicText(text = SHOW_DIALOG, modifier = Modifier.clickable { actions.showDialog() })
            BasicText(text = OPEN_PAGE, modifier = Modifier.clickable { actions.openPage() })
            BasicText(text = OPEN_WINDOW, modifier = Modifier.clickable { actions.openWindow() })
        }
    }
}
