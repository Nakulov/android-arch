package io.github.nakulov.strata.sample.tabs.note.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.tabs.NOTE_ROUTE_RESOURCE
import io.github.nakulov.strata.sample.tabs.makeRoutesJson
import io.kotest.core.spec.style.BehaviorSpec

class NoteRouteSpec : BehaviorSpec({
    // Маршрут попадает в сохранённое дерево: образец ловит смену имени и формата.
    withJson(json = makeRoutesJson()) {
        shouldDecodeTest<Route>(resource = NOTE_ROUTE_RESOURCE, expected = NoteRoute)
        shouldEncodeTest<Route>(value = NoteRoute, resource = NOTE_ROUTE_RESOURCE)
    }
})
