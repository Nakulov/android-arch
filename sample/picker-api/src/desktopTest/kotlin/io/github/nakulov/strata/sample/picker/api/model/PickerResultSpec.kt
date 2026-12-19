package io.github.nakulov.strata.sample.picker.api.model

import io.github.nakulov.kotestkit.serialization.withJson
import io.kotest.core.spec.style.BehaviorSpec

class PickerResultSpec : BehaviorSpec({
    // Незабранный результат попадает в сохранённое дерево: образец ловит смену формата.
    withJson {
        shouldDecodeTest(resource = PICKED_RESOURCE, expected = PickerResult.Picked(color = PICKED_COLOR))
        shouldEncodeTest(value = PickerResult.Picked(color = PICKED_COLOR), resource = PICKED_RESOURCE)
        shouldDecodeTest(resource = CLEARED_RESOURCE, expected = PickerResult.Cleared)
        shouldEncodeTest(value = PickerResult.Cleared, resource = CLEARED_RESOURCE)
    }
})
