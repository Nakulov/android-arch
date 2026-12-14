package io.github.nakulov.strata.sample.app.desktop.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.LocalNavigator
import io.github.nakulov.strata.navigation.host.LocalResultReceiver

private const val SCREEN_PADDING = 16
private const val TAKE_RESULT = "Забрать результат"
private const val RESULT_PREFIX = "Результат: "
private const val NO_RESULT = "нет"

// Экран демо: заголовок, команды кнопками (надпись → команда, по порядку) и забор результата записи.
@Composable
fun DemoScreen(title: String, actions: Map<String, NavigationCommand>) {
    val navigator = LocalNavigator.current
    val receiver = LocalResultReceiver.current
    var result by remember { mutableStateOf<NavigationResult?>(value = null) }
    Column(
        modifier = Modifier
            .background(Color.White)
            .padding(all = SCREEN_PADDING.dp),
    ) {
        BasicText(text = title)
        actions.forEach { (label, command) ->
            BasicText(
                text = label,
                modifier = Modifier.clickable { navigator.execute(command) },
            )
        }
        BasicText(
            text = TAKE_RESULT,
            modifier = Modifier.clickable { result = receiver.takeResult() },
        )
        BasicText(text = RESULT_PREFIX + (result?.toString() ?: NO_RESULT))
    }
}
