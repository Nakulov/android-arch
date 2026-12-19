package io.github.nakulov.strata.sample.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.LocalNavigator
import io.github.nakulov.strata.sample.tabs.note.router.NoteRoute
import io.github.nakulov.strata.sample.tabs.page.router.PageRoute

private const val SCREEN_PADDING = 16
private const val DEPTH_SEPARATOR = " · глубина "
private const val COUNT_PREFIX = "Счёт: "
private const val INCREMENT = "Плюс один"
private const val DEEPER = "Глубже"
private const val OPEN_NOTE = "Заметка"

// Страница вкладки: счёт — в rememberSaveable, фоновая вкладка возвращается с ним; «Глубже» кладёт страницу в стек
// вкладки, «Заметка» открывает диалог поверх оболочки.
@Composable
internal fun TabPage(route: PageRoute) {
    val navigator = LocalNavigator.current
    var count by rememberSaveable { mutableIntStateOf(value = 0) }
    Column(
        modifier = Modifier.fillMaxSize()
            .background(Color.White)
            .padding(all = SCREEN_PADDING.dp),
    ) {
        BasicText(text = route.title + DEPTH_SEPARATOR + route.depth)
        BasicText(text = COUNT_PREFIX + count)
        BasicText(text = INCREMENT, modifier = Modifier.clickable { count++ })
        BasicText(
            text = DEEPER,
            modifier = Modifier.clickable {
                navigator.execute(NavigationCommand.Push(route = route.copy(depth = route.depth + 1)))
            },
        )
        BasicText(
            text = OPEN_NOTE,
            modifier = Modifier.clickable { navigator.execute(NavigationCommand.Push(route = NoteRoute)) },
        )
    }
}
