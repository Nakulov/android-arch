package io.github.nakulov.strata.navigation.host

import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.nakulov.strata.navigation.command.NavigationCommand

// Исключение KT-TEST-6: экран теста хоста. По клику забирает результат записи и выполняет команду своим Navigator;
// при входе в композицию отмечает, в который раз показан (счётчик — rememberSaveable записи); ViewModel записи
// отмечает очистку. По событиям проверяется, что хост дал экрану его запись и её декораторы.
@Composable
fun RouteTestScreen(
    label: String,
    command: NavigationCommand,
    events: HostEvents,
) {
    val navigator = LocalNavigator.current
    val receiver = LocalResultReceiver.current
    var shownCount by rememberSaveable { mutableIntStateOf(value = 0) }
    viewModel<ViewModel> {
        object : ViewModel() {
            override fun onCleared() {
                events.onViewModelCleared(label)
            }
        }
    }
    LaunchedEffect(Unit) {
        shownCount += 1
        events.onShown(label, shownCount)
    }
    BasicText(
        text = label,
        modifier = Modifier.clickable {
            events.onResult(receiver.takeResult())
            events.onExecuted(navigator.execute(command))
        },
    )
}
