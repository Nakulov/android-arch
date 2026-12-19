package io.github.nakulov.strata.sample.picker.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class PickerRouteSpec : BehaviorSpec({
    // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
    withJson(json = makePickerRouteJson()) {
        shouldDecodeTest<Route>(resource = PICKER_ROUTE_RESOURCE, expected = makeRedPickerRoute())
        shouldEncodeTest<Route>(value = makeRedPickerRoute(), resource = PICKER_ROUTE_RESOURCE)
        shouldDecodeTest<Route>(resource = PICKER_EMPTY_ROUTE_RESOURCE, expected = makeEmptyPickerRoute())
        shouldEncodeTest<Route>(value = makeEmptyPickerRoute(), resource = PICKER_EMPTY_ROUTE_RESOURCE)
    }
})
