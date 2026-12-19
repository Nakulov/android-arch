package io.github.nakulov.strata.sample.windows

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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.LocalNavigator
import io.github.nakulov.strata.sample.windows.main.router.WindowOpener
import io.github.nakulov.strata.sample.windows.page.router.PageRoute

private const val SCREEN_PADDING = 16
private const val FIRST_PAGE = 1
private const val TITLE = "Окна и Esc"
private const val INPUT_HINT = "Esc в поле ввода не уводит назад"
private const val SHOW_DIALOG = "Показать диалог"
private const val DIALOG_TEXT = "Esc закрывает только диалог"
private const val OPEN_PAGE = "Открыть страницу"
private const val OPEN_WINDOW = "Новое окно"

// Главный экран примера: поле ввода и обычный Compose Dialog — для ручной проверки Esc; страница в этом окне и
// новое окно со своим стеком.
@Composable
internal fun WindowsHome(opener: WindowOpener) {
    val navigator = LocalNavigator.current
    var text by rememberSaveable { mutableStateOf(value = INPUT_HINT) }
    var isDialogShown by remember { mutableStateOf(value = false) }
    Column(
        modifier = Modifier.background(Color.White)
            .padding(all = SCREEN_PADDING.dp),
    ) {
        BasicText(text = TITLE)
        BasicTextField(value = text, onValueChange = { value -> text = value })
        BasicText(text = SHOW_DIALOG, modifier = Modifier.clickable { isDialogShown = true })
        BasicText(
            text = OPEN_PAGE,
            modifier = Modifier.clickable {
                navigator.execute(NavigationCommand.Push(route = PageRoute(number = FIRST_PAGE)))
            },
        )
        BasicText(
            text = OPEN_WINDOW,
            modifier = Modifier.clickable { opener.open(PageRoute(number = FIRST_PAGE)) },
        )
    }
    if (isDialogShown) {
        Dialog(onDismissRequest = { isDialogShown = false }) {
            BasicText(
                text = DIALOG_TEXT,
                modifier = Modifier.background(Color.White)
                    .padding(all = SCREEN_PADDING.dp),
            )
        }
    }
}
