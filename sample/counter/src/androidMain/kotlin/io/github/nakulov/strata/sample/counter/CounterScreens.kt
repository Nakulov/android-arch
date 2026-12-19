package io.github.nakulov.strata.sample.counter

import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import io.github.nakulov.strata.sample.counter.main.CounterScreen
import io.github.nakulov.strata.sample.counter.main.router.CounterRoute
import io.github.nakulov.strata.sample.counter.main.view.ToastSavedCountNotice
import io.github.nakulov.strata.sample.counter.picker.CounterPickerScreen
import io.github.nakulov.strata.sample.counter.picker.router.CounterPickerRoute

/**
 * Экраны счётчика для `Screens` приложения: счётчик открывается маршрутом [CounterRoute], выбор числа — диалог,
 * который открывает сам счётчик.
 */
fun createCounterScreens(): Set<ScreenFactory<*>> {
    return setOf(
        // Экран — в remember: при перекомпоновке родителя View не создаётся заново.
        screen<CounterRoute> { _ ->
            val context = LocalContext.current
            val counterScreen = remember(context) { CounterScreen(ToastSavedCountNotice(context)) }
            counterScreen.Content()
        },
        screen<CounterPickerRoute, CounterPickerResult>(presentation = DialogPresentation()) { _ ->
            val pickerScreen = remember { CounterPickerScreen() }
            pickerScreen.Content()
        },
    )
}
