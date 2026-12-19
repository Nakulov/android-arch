package io.github.nakulov.strata.sample.windows

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.LocalNavigator
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.sample.windows.page.router.PageRoute

private const val SCREEN_PADDING = 16
private const val PAGE_PREFIX = "Страница "
private const val NEXT = "Дальше"

// Страница стека окна: следующая — в том же окне. ViewModel страницы пишет очистку в лог: при уходе «назад» и при
// закрытии окна.
@Composable
internal fun WindowsPage(route: PageRoute, logger: StrataNavigationLogger) {
    val navigator = LocalNavigator.current
    viewModel { PageViewModel(route.number, logger) }
    Column(
        modifier = Modifier.background(Color.White)
            .padding(all = SCREEN_PADDING.dp),
    ) {
        BasicText(text = PAGE_PREFIX + route.number)
        BasicText(
            text = NEXT,
            modifier = Modifier.clickable {
                navigator.execute(NavigationCommand.Push(route = PageRoute(number = route.number + 1)))
            },
        )
    }
}
