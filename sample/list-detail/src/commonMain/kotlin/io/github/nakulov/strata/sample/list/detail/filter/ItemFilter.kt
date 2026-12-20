package io.github.nakulov.strata.sample.list.detail.filter

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.LocalNavigator
import io.github.nakulov.strata.sample.list.detail.api.model.FilterResult
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.filter.view.getFilterTitle

private const val SCREEN_PADDING = 16
private const val TITLE = "Фильтр списка"

// Выбор закрывает sheet с результатом: его получает список, открывший фильтр, а не элемент под sheet.
@Composable
internal fun ItemFilter() {
    val navigator = LocalNavigator.current
    Column(
        modifier = Modifier.fillMaxWidth()
            .background(Color.White)
            .padding(all = SCREEN_PADDING.dp),
    ) {
        BasicText(text = TITLE)
        ItemFilter.entries.forEach { filter ->
            BasicText(
                text = getFilterTitle(filter),
                modifier = Modifier.clickable {
                    navigator.execute(NavigationCommand.Pop(result = FilterResult(filter = filter)))
                },
            )
        }
    }
}
