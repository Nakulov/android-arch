package io.github.nakulov.strata.navigation.material3.scene

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.LocalNavigator
import io.github.nakulov.strata.navigation.host.LocalResultReceiver

// Экран теста sheet: касание надписи label выполняет команду, касание «label: результат» забирает результат записи.
@Composable
internal fun SheetTestScreen(
    label: String,
    command: NavigationCommand,
    height: Int = SHEET_LOW_HEIGHT,
) {
    val navigator = LocalNavigator.current
    val receiver = LocalResultReceiver.current
    var result by remember { mutableStateOf<NavigationResult?>(value = null) }
    Column(modifier = Modifier.height(height.dp)) {
        BasicText(text = label, modifier = Modifier.clickable { navigator.execute(command) })
        BasicText(
            text = label + SHEET_RESULT_SEPARATOR + result,
            modifier = Modifier.clickable { result = receiver.takeResult() },
        )
    }
}
