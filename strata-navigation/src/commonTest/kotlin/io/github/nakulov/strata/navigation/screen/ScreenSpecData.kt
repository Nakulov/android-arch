package io.github.nakulov.strata.navigation.screen

import io.github.nakulov.strata.navigation.TestResult
import io.github.nakulov.strata.navigation.TestRoute
import kotlinx.serialization.KSerializer
import kotlinx.serialization.serializer

// Общие данные ScreensSpec и ScreenBuilderSpec: сборщик проверяется на тех же фабриках, что регистрирует реестр.
fun makePickerScreen(): ScreenFactory<TestRoute.Picker> {
    return screen<TestRoute.Picker>(result = ResultType.of<TestResult>()) { _ -> }
}

fun makePickerRouteSerializer(): KSerializer<TestRoute.Picker> {
    return serializer<TestRoute.Picker>()
}
