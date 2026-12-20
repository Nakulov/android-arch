package io.github.nakulov.strata.sample.list.detail.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.navigation.command.IfExists
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.LocalNavigator
import io.github.nakulov.strata.navigation.host.LocalResultReceiver
import io.github.nakulov.strata.navigation.host.LocalRoutesAbove
import io.github.nakulov.strata.sample.list.detail.api.model.FilterResult
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRoute
import io.github.nakulov.strata.sample.list.detail.filter.router.ItemFilterRoute
import io.github.nakulov.strata.sample.list.detail.filter.view.getFilterTitle
import kotlinx.coroutines.flow.filter

private const val ITEM_COUNT = 5
private const val ITEM_PADDING = 16
private const val ITEM_TITLE = "Открыть элемент "
private const val FILTER_PREFIX = "Фильтр: "
private const val OPEN_FILTER = "Выбрать фильтр"
private val SELECTED_COLOR = Color.LightGray

// Список меняет деталь через OnSelf, а фильтр открывает через OnTop: над ним на вершине стека открыта деталь, и она
// должна остаться. PopTo — тап по открытому элементу оставляет его как есть. Подсветка — из дерева: верна после
// «назад» и когда над деталью открыты настройки.
@Composable
internal fun ItemList(title: String) {
    val navigator = LocalNavigator.current
    val selectedFilter = rememberSelectedFilter()
    val openItem = LocalRoutesAbove.current
        .filterIsInstance<ItemDetailRoute>()
        .firstOrNull()
    Column(
        modifier = Modifier.fillMaxSize()
            .background(Color.White),
    ) {
        BasicText(text = title, modifier = Modifier.padding(all = ITEM_PADDING.dp))
        BasicText(
            text = FILTER_PREFIX + getFilterTitle(selectedFilter),
            modifier = Modifier.padding(all = ITEM_PADDING.dp),
        )
        BasicText(
            text = OPEN_FILTER,
            modifier = Modifier.clickable { navigator.execute(createFilterCommand()) }
                .padding(all = ITEM_PADDING.dp),
        )
        repeat(ITEM_COUNT) { index ->
            val route = ItemDetailRoute(id = index + 1)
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

// Фильтр — результат экрана, открытого OnTop: список забирает его по сигналу, пока sheet ещё уезжает.
@Composable
private fun rememberSelectedFilter(): ItemFilter {
    val receiver = LocalResultReceiver.current
    var selectedFilter by rememberSaveable { mutableStateOf(ItemFilter.All) }
    LaunchedEffect(receiver) {
        receiver.hasPendingResult
            .filter { hasResult -> hasResult }
            .collect {
                val result = receiver.takeResult()
                if (result is FilterResult) {
                    selectedFilter = result.filter
                }
            }
    }
    return selectedFilter
}

private fun createOpenCommand(route: ItemDetailRoute): NavigationCommand {
    return NavigationCommand.OnSelf(
        command = NavigationCommand.Push(route = route, ifExists = IfExists.PopTo),
    )
}

private fun createFilterCommand(): NavigationCommand {
    return NavigationCommand.OnTop(push = NavigationCommand.Push(route = ItemFilterRoute))
}
