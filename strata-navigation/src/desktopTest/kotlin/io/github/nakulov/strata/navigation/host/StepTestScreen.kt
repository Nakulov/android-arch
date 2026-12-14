package io.github.nakulov.strata.navigation.host

import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.nakulov.strata.navigation.command.NavigationCommand

// Исключение KT-TEST-6: экран-шаг теста хоста. Берёт ViewModel оболочки из parent фабрикой без инициализаторов —
// в чужом хранилище ViewModel нет, и фабрика уронит тест — и отмечает её подпись; по клику выполняет команду.
@Composable
fun StepTestScreen(
    label: String,
    parent: ViewModelStoreOwner,
    command: NavigationCommand,
    events: HostEvents,
) {
    val navigator = LocalNavigator.current
    val shellViewModel = remember(parent) {
        ViewModelProvider.create(parent.viewModelStore, viewModelFactory { })
            .get(ShellTestViewModel::class)
    }
    LaunchedEffect(Unit) {
        events.onParentViewModel(label, shellViewModel.label)
    }
    BasicText(
        text = label,
        modifier = Modifier.clickable { events.onExecuted(navigator.execute(command)) },
    )
}
