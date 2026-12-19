package io.github.nakulov.strata.sample.windows.main.router

import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec
import kotlinx.serialization.serializer

// Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
class WindowsRouteSpec : BehaviorSpec({
    shouldReturnTest(expected = "windows_home") {
        val descriptor = serializer<WindowsRoute>().descriptor
        descriptor.serialName
    }
})
