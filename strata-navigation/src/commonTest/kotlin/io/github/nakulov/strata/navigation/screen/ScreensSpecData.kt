package io.github.nakulov.strata.navigation.screen

import io.github.nakulov.strata.navigation.TestResult
import io.github.nakulov.strata.navigation.TestRoute
import kotlinx.serialization.KSerializer
import kotlinx.serialization.serializer

const val SCREENS_ITEM_KEY = 7L
const val DUPLICATE_HOME_MESSAGE = "Маршрут зарегистрирован в Screens дважды: Home"
const val UNREGISTERED_ITEM_MESSAGE = "Экран не зарегистрирован в Screens: Item"

fun makeHomeScreen(): ScreenFactory<TestRoute.Home> {
    return screen<TestRoute.Home> { _ -> }
}

fun makePickerScreen(): ScreenFactory<TestRoute.Picker> {
    return screen<TestRoute.Picker>(result = ResultType.of<TestResult>()) { _ -> }
}

fun makeRegisteredScreens(): Screens {
    return Screens(setOf(makeHomeScreen(), makePickerScreen()))
}

fun makeScreensPickedResult(): TestResult {
    return TestResult.Picked(id = SCREENS_ITEM_KEY)
}

fun makeScreensItemRoute(): TestRoute {
    return TestRoute.Item(id = SCREENS_ITEM_KEY)
}

fun makePickerRouteSerializer(): KSerializer<TestRoute.Picker> {
    return serializer<TestRoute.Picker>()
}

fun makePickedResultSerializer(): KSerializer<TestResult.Picked> {
    return serializer<TestResult.Picked>()
}
