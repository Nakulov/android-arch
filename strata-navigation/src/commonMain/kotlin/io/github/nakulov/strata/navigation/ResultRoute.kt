package io.github.nakulov.strata.navigation

/**
 * Маршрут экрана с результатом: [O] — тип результата `Pop(result = …)` экрану под ним; несколько результатов —
 * `sealed`-родитель. Регистрация берёт тип отсюда: `screen<PickerRoute, PickerResult> { … }` — другой тип не
 * компилируется.
 */
public interface ResultRoute<out O : NavigationResult> : Route
