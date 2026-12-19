package io.github.nakulov.strata.sample.windows.dialog.router

import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.style.BehaviorSpec
import kotlinx.serialization.serializer

// Маршрут лежит в сохранённом дереве: смена имени сбросила бы стек пользователя.
class DialogRouteSpec : BehaviorSpec({
    shouldReturnTest(expected = "windows_dialog") {
        val descriptor = serializer<DialogRoute>().descriptor
        descriptor.serialName
    }
})
