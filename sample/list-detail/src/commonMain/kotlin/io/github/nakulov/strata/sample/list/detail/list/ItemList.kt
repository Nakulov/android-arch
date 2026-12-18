package io.github.nakulov.strata.sample.list.detail.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.navigation.command.IfExists
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.LocalNavigator
import io.github.nakulov.strata.navigation.host.LocalRoutesAbove
import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute

private const val ITEM_COUNT = 5
private const val ITEM_PADDING = 16
private const val ITEM_TITLE = "Открыть элемент "
private val SELECTED_COLOR = Color.LightGray

// Список меняет деталь через OnSelf: над ним на вершине стека открыта другая. PopTo — тап по открытому элементу
// оставляет его как есть. Подсветка — из дерева: верна после «назад» и когда над деталью открыты настройки.
@Composable
internal fun ItemList(title: String) {
    val navigator = LocalNavigator.current
    val openItem = LocalRoutesAbove.current
        .filterIsInstance<ListDetailRoute.Item>()
        .firstOrNull()
    Column(
        modifier = Modifier.fillMaxSize()
            .background(Color.White),
    ) {
        BasicText(text = title, modifier = Modifier.padding(all = ITEM_PADDING.dp))
        repeat(ITEM_COUNT) { index ->
            val route = ListDetailRoute.Item(id = index + 1)
            val isOpen = route == openItem
            BasicText(
                text = ITEM_TITLE + route.id,
                modifier = Modifier.fillMaxWidth()
                    .background(if (isOpen) SELECTED_COLOR else Color.White)
                    .selectable(
                        selected = isOpen,
                        onClick = { navigator.execute(createOpenCommand(route)) },
                    )
                    .padding(all = ITEM_PADDING.dp),
            )
        }
    }
}

private fun createOpenCommand(route: ListDetailRoute.Item): NavigationCommand {
    return NavigationCommand.OnSelf(
        command = NavigationCommand.Push(route = route, ifExists = IfExists.PopTo),
    )
}
