package io.github.nakulov.strata.sample.counter

import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.counter.api.CounterPickerContract
import io.github.nakulov.strata.sample.counter.main.CounterScreen
import io.github.nakulov.strata.sample.counter.main.router.CounterRoute
import io.github.nakulov.strata.sample.counter.main.view.ToastSavedCountNotice

/**
 * Экраны счётчика для `Screens` приложения: открывается маршрутом [CounterRoute], выбор числа — через [picker],
 * экран выбора даёт приложение.
 */
fun createCounterScreens(picker: CounterPickerContract): Set<ScreenFactory<*>> {
    return setOf(
        // Экран — в remember: при перекомпоновке родителя View не создаётся заново.
        screen<CounterRoute> { _ ->
            val context = LocalContext.current
            val counterScreen = remember(context, picker) { CounterScreen(picker, ToastSavedCountNotice(context)) }
            counterScreen.Content()
        },
    )
}
