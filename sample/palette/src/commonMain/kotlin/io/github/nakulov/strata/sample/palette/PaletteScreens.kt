package io.github.nakulov.strata.sample.palette

import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.palette.main.PaletteScreen
import io.github.nakulov.strata.sample.palette.main.router.PaletteRoute
import io.github.nakulov.strata.sample.picker.api.PickerContract

/**
 * Экраны примера «между модулями» для `Screens` приложения: пример открывается маршрутом [PaletteRoute], выбор
 * цвета — через [picker]; реализацию контракта и экраны выбора даёт приложение из `sample:picker`.
 */
fun createPaletteScreens(picker: PickerContract): Set<ScreenFactory<*>> {
    return setOf(
        screen<PaletteRoute> { _ ->
            val paletteScreen = remember(picker) { PaletteScreen(picker) }
            paletteScreen.Content()
        },
    )
}
