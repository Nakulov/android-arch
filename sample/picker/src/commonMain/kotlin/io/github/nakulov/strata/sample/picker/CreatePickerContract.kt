package io.github.nakulov.strata.sample.picker

import io.github.nakulov.strata.sample.picker.api.PickerContract
import io.github.nakulov.strata.sample.picker.main.router.PickerRoute

/** Контракт выбора цвета: приложение передаёт его модулю, который открывает выбор. */
fun createPickerContract(): PickerContract {
    return PickerContract { input -> PickerRoute(selected = input.selected) }
}
