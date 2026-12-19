package io.github.nakulov.strata.sample.sheet

import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.material3.presentation.BottomSheetPresentation
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.sheet.api.model.SheetResult
import io.github.nakulov.strata.sample.sheet.counter.SheetScreen
import io.github.nakulov.strata.sample.sheet.counter.router.SheetRoute
import io.github.nakulov.strata.sample.sheet.home.SheetHomeScreen
import io.github.nakulov.strata.sample.sheet.home.router.SheetHomeRoute

/**
 * Экраны примера «sheet» для `Screens` приложения; пример открывается маршрутом [SheetHomeRoute]. Приложение
 * передаёт в `StrataNavHost` стратегию `rememberBottomSheetStrategy()` — без неё экран sheet займёт всё окно.
 */
fun createSheetScreens(): Set<ScreenFactory<*>> {
    return setOf(
        screen<SheetHomeRoute> { _ ->
            val homeScreen = remember { SheetHomeScreen() }
            homeScreen.Content()
        },
        screen<SheetRoute, SheetResult>(presentation = BottomSheetPresentation()) { _ ->
            val sheetScreen = remember { SheetScreen() }
            sheetScreen.Content()
        },
    )
}
