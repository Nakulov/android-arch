package io.github.nakulov.strata.sample.sheet.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.LocalNavigator
import io.github.nakulov.strata.navigation.host.LocalResultReceiver
import io.github.nakulov.strata.sample.sheet.navigation.SheetResult
import io.github.nakulov.strata.sample.sheet.navigation.SheetRoute
import kotlinx.coroutines.flow.filter

private const val SCREEN_PADDING = 16
private const val OPEN_SHEET = "Открыть sheet"
private const val RESULT_PREFIX = "Результат: "
private const val NO_RESULT = "нет"

// Экран под sheet: виден, пока sheet открыт, и забирает результат по сигналу — sheet в это время ещё уезжает.
@Composable
internal fun SheetHome() {
    val navigator = LocalNavigator.current
    val receiver = LocalResultReceiver.current
    var resultText by rememberSaveable { mutableStateOf(NO_RESULT) }
    LaunchedEffect(receiver) {
        receiver.hasPendingResult
            .filter { hasResult -> hasResult }
            .collect {
                val result = receiver.takeResult()
                if (result is SheetResult) {
                    resultText = result.count.toString()
                }
            }
    }
    Column(
        modifier = Modifier.fillMaxSize()
            .background(Color.White)
            .padding(all = SCREEN_PADDING.dp),
    ) {
        BasicText(
            text = OPEN_SHEET,
            modifier = Modifier.clickable { navigator.execute(NavigationCommand.Push(route = SheetRoute.Counter)) },
        )
        BasicText(text = RESULT_PREFIX + resultText)
    }
}
