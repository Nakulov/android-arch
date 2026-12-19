package io.github.nakulov.strata.sample.picker

import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.picker.api.model.PickerResult
import io.github.nakulov.strata.sample.picker.main.PickerScreen
import io.github.nakulov.strata.sample.picker.main.router.PickerRoute

/**
 * Экраны выбора цвета для `Screens` приложения: выбор — диалог, открывается через `createPickerContract()`. Без
 * этих фабрик в `Screens` маршрут контракта — ошибка при первом открытии.
 */
fun createPickerScreens(): Set<ScreenFactory<*>> {
    return setOf(
        // Экран — в remember: при перекомпоновке родителя View не создаётся заново.
        screen<PickerRoute, PickerResult>(presentation = DialogPresentation()) { route ->
            val pickerScreen = remember(route) { PickerScreen(route.selected) }
            pickerScreen.Content()
        },
    )
}
