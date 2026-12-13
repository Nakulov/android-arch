package io.github.nakulov.strata.navigation.screen

import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.navigation.TestResult
import io.github.nakulov.strata.navigation.TestRoute
import io.kotest.core.spec.style.BehaviorSpec

// Данные — из ScreensSpecData: сборщик проверяется на тех же фабриках, что регистрирует реестр.
class ScreenBuilderSpec : BehaviorSpec({
    val factory = makePickerScreen()

    shouldReturnTest(expected = TestRoute.Picker::class) {
        factory.routeClass
    }
    shouldReturnTest(expected = makePickerRouteSerializer()) {
        factory.routeSerializer
    }
    shouldReturnTest(expected = FullScreenPresentation) {
        factory.presentation
    }
    shouldReturnTest(expected = TestResult::class) {
        factory.resultType
            ?.resultClass
    }
})
