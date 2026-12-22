package io.github.nakulov.strata.sample.counter.picker.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.kotest.core.spec.style.BehaviorSpec

class CounterPickerRouteSpec : BehaviorSpec({
    // Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
    withJson(json = makeCounterPickerRouteJson()) {
        shouldDecodeTest<Route>(resource = COUNTER_PICKER_ROUTE_RESOURCE, expected = CounterPickerRoute)
        shouldEncodeTest<Route>(value = CounterPickerRoute, resource = COUNTER_PICKER_ROUTE_RESOURCE)
    }
})
