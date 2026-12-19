package io.github.nakulov.strata.sample.picker.api

import io.github.nakulov.strata.navigation.contract.ResultScreenContract
import io.github.nakulov.strata.sample.picker.api.model.PickerInput
import io.github.nakulov.strata.sample.picker.api.model.PickerResult

/**
 * Открытие экрана выбора цвета из другого модуля: маршрут — `internal` в `sample:picker`, реализацию даёт
 * `createPickerContract()`. Результат — [PickerResult] в `Router.onResult` открывшего экрана.
 */
fun interface PickerContract : ResultScreenContract<PickerInput, PickerResult>
