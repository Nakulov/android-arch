package io.github.nakulov.strata.sample.picker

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
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.navigation.host.LocalNavigator
import io.github.nakulov.strata.sample.picker.api.model.PickerResult

private const val SCREEN_PADDING = 16
private const val TITLE_PREFIX = "Выбор цвета · сейчас: "
private const val NOTHING_SELECTED = "нет"
private const val PICK_PREFIX = "Выбрать: "
private const val CLEAR = "Сбросить"

private val COLORS = listOf("красный", "зелёный")

// Экран выбора цвета: закрывается результатом экрану под ним — выбранный цвет или сброс.
@Composable
internal fun PickerScreen(selected: String?) {
    val navigator = LocalNavigator.current
    Column(
        modifier = Modifier.background(Color.White)
            .padding(all = SCREEN_PADDING.dp),
    ) {
        BasicText(text = TITLE_PREFIX + (selected ?: NOTHING_SELECTED))
        COLORS.forEach { color ->
            BasicText(
                text = PICK_PREFIX + color,
                modifier = Modifier.clickable { close(navigator, PickerResult.Picked(color = color)) },
            )
        }
        BasicText(text = CLEAR, modifier = Modifier.clickable { close(navigator, PickerResult.Cleared) })
    }
}

private fun close(navigator: Navigator, result: PickerResult) {
    navigator.execute(NavigationCommand.Pop(result = result))
}
