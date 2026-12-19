package io.github.nakulov.strata.sample.windows.page.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec
import kotlinx.serialization.serializer

// Маршрут лежит в сохранённом дереве: смена имени или поля сбросила бы стек пользователя.
class PageRouteSpec : BehaviorSpec({
    shouldReturnTest(expected = "windows_page") {
        val descriptor = serializer<PageRoute>().descriptor
        descriptor.serialName
    }

    withJson {
        shouldDecodeTest(resource = PAGE_ROUTE_RESOURCE, expected = PageRoute(number = 2))
        shouldEncodeTest(value = PageRoute(number = 2), resource = PAGE_ROUTE_RESOURCE)
    }
})
