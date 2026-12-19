package io.github.nakulov.strata.sample.picker

import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.picker.api.model.PickerResult
import io.github.nakulov.strata.sample.picker.main.router.PickerRoute

/**
 * Экраны выбора цвета для `Screens` приложения: выбор — диалог, открывается через `createPickerContract()`. Без
 * этих фабрик в `Screens` маршрут контракта — ошибка при первом открытии.
 */
fun createPickerScreens(): Set<ScreenFactory<*>> {
    return setOf(
        screen<PickerRoute, PickerResult>(presentation = DialogPresentation()) { route ->
            PickerScreen(route.selected)
        },
    )
}
