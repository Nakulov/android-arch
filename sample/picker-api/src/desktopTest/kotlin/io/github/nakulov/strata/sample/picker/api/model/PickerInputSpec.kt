package io.github.nakulov.strata.sample.picker.api.model

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec

class PickerInputSpec : BehaviorSpec({
    shouldReturnTest(expected = null, options = TestOptions(name = "вход без выбранного цвета")) {
        PickerInput().selected
    }
})
