package io.github.nakulov.strata.sample.list.detail.detail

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
import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute

private const val SCREEN_PADDING = 16
private const val TITLE = "Элемент "
private const val COUNT_PREFIX = "Счёт: "
private const val INCREMENT = "Плюс один"
private const val OPEN_SETTINGS = "Настройки элемента"

// Счёт — в rememberSaveable: тап по уже открытому элементу и смена ширины окна его не сбрасывают.
@Composable
internal fun ItemDetail(id: Int) {
    val navigator = LocalNavigator.current
    var count by rememberSaveable { mutableIntStateOf(value = 0) }
    Column(
        modifier = Modifier.fillMaxSize()
            .background(Color.White)
            .padding(all = SCREEN_PADDING.dp),
    ) {
        BasicText(text = TITLE + id)
        BasicText(text = COUNT_PREFIX + count)
        BasicText(text = INCREMENT, modifier = Modifier.clickable { count++ })
        BasicText(
            text = OPEN_SETTINGS,
            modifier = Modifier.clickable {
                navigator.execute(NavigationCommand.Push(route = ListDetailRoute.Settings))
            },
        )
    }
}
