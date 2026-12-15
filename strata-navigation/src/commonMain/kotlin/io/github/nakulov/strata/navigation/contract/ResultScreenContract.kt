package io.github.nakulov.strata.navigation.contract

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.ResultRoute

/**
 * Контракт экрана с результатом [O]: маршрут несёт тип результата, реализация с маршрутом другого результата не
 * компилируется — `fun interface PickerContract : ResultScreenContract<PickerInput, PickerResult>`. Результат
 * приходит в `Router.onResult` экрана, который открыл.
 */
public fun interface ResultScreenContract<I, O : NavigationResult> : ScreenContract<I> {

    override fun createRoute(input: I): ResultRoute<O>
}
