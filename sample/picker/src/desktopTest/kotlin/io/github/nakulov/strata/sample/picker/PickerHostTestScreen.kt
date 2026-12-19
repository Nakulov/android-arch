package io.github.nakulov.strata.sample.picker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.navigation.host.LocalNavigator
import io.github.nakulov.strata.navigation.host.LocalResultReceiver
import io.github.nakulov.strata.sample.picker.api.PickerContract
import io.github.nakulov.strata.sample.picker.api.model.PickerInput

private const val RESULT_PREFIX = "Результат: "

// Фикстура UI-теста: экран под выбором — открывает его через контракт с текущим цветом и по клику показывает
// забранный результат. Надписи — константы спеки: тест жмёт их же.
@Composable
internal fun PickerHostTestScreen() {
    val navigator = LocalNavigator.current
    val receiver = LocalResultReceiver.current
    val contract = remember { createPickerContract() }
    var result by remember { mutableStateOf<NavigationResult?>(value = null) }
    Column {
        BasicText(text = OPEN_PICKER_TEXT, modifier = Modifier.clickable { openPicker(navigator, contract) })
        BasicText(text = TAKE_RESULT_TEXT, modifier = Modifier.clickable { result = receiver.takeResult() })
        BasicText(text = RESULT_PREFIX + result)
    }
}

private fun openPicker(navigator: Navigator, contract: PickerContract) {
    navigator.execute(NavigationCommand.Push(route = contract.createRoute(PickerInput(selected = SELECTED_COLOR))))
}
