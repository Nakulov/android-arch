package io.github.nakulov.strata.sample.list.detail.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.LocalNavigator

private const val SCREEN_PADDING = 16
private const val TITLE = "Настройки поверх элемента"
private const val BACK = "Назад к элементу"

@Composable
internal fun ItemSettings() {
    val navigator = LocalNavigator.current
    Column(
        modifier = Modifier.fillMaxSize()
            .background(Color.White)
            .padding(all = SCREEN_PADDING.dp),
    ) {
        BasicText(text = TITLE)
        BasicText(text = BACK, modifier = Modifier.clickable { navigator.execute(NavigationCommand.Pop()) })
    }
}
