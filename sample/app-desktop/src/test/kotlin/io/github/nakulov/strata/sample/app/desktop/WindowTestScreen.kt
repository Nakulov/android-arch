package io.github.nakulov.strata.sample.app.desktop

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.LocalNavigator

/** Экран [WindowTestRoute]: номер страницы и переход на следующую в том же окне. */
@Composable
fun WindowTestScreen(route: WindowTestRoute) {
    val navigator = LocalNavigator.current
    Column {
        BasicText(text = PAGE_TITLE_PREFIX + route.number)
        BasicText(
            text = PAGE_NEXT,
            modifier = Modifier.clickable {
                navigator.execute(NavigationCommand.Push(route = WindowTestRoute(number = route.number + 1)))
            },
        )
    }
}
