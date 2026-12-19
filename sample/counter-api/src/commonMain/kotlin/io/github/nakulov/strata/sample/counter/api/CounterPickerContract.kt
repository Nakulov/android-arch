package io.github.nakulov.strata.sample.counter.api

import io.github.nakulov.strata.navigation.contract.ResultScreenContract
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult

/**
 * Выбор числа для счётчика: экран выбора даёт приложение, счётчик знает только контракт. Результат —
 * [CounterPickerResult] в `Router.onResult` счётчика.
 */
fun interface CounterPickerContract : ResultScreenContract<Unit, CounterPickerResult>
