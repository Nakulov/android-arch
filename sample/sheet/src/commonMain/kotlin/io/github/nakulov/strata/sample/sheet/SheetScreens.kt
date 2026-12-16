package io.github.nakulov.strata.sample.sheet

import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.material3.presentation.BottomSheetPresentation
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.sheet.home.SheetHome
import io.github.nakulov.strata.sample.sheet.navigation.SheetResult
import io.github.nakulov.strata.sample.sheet.navigation.SheetRoute
import io.github.nakulov.strata.sample.sheet.screen.SheetScreen

/**
 * Экраны примера «sheet» для `Screens` приложения; пример открывается маршрутом [SheetRoute.Home]. Приложение
 * передаёт в `StrataNavHost` стратегию `rememberBottomSheetStrategy()` — без неё экран sheet займёт всё окно.
 */
fun createSheetScreens(): Set<ScreenFactory<*>> {
    return setOf(
        screen<SheetRoute.Home> { _ -> SheetHome() },
        screen<SheetRoute.Counter, SheetResult>(presentation = BottomSheetPresentation()) { _ ->
            val sheetScreen = remember { SheetScreen() }
            sheetScreen.Content()
        },
    )
}
