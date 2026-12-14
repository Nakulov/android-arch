package io.github.nakulov.strata.sample.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.LocalNavigator

private const val DIALOG_PADDING = 16
private const val NOTE = "Заметка поверх вкладок"
private const val CLOSE = "Закрыть"

// Диалог из вкладки: хост рисует его поверх оболочки, панель вкладок под ним.
@Composable
internal fun NoteDialog() {
    val navigator = LocalNavigator.current
    Column(
        modifier = Modifier.background(Color.White)
            .padding(all = DIALOG_PADDING.dp),
    ) {
        BasicText(text = NOTE)
        BasicText(text = CLOSE, modifier = Modifier.clickable { navigator.execute(NavigationCommand.Pop()) })
    }
}
