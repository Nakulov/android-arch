package io.github.nakulov.strata.navigation.screen

import io.github.nakulov.strata.navigation.ITEM_KEY
import io.github.nakulov.strata.navigation.TestResult
import io.github.nakulov.strata.navigation.TestRoute
import kotlinx.serialization.KSerializer
import kotlinx.serialization.serializer

const val DUPLICATE_HOME_MESSAGE = "Маршрут зарегистрирован в Screens дважды: Home"
const val UNREGISTERED_ITEM_MESSAGE = "Экран не зарегистрирован в Screens: Item"
const val EXPLAINED_ITEM_MESSAGE = "Экран Item не подключён к приложению"

fun makeHomeScreen(): ScreenFactory<TestRoute.Home> {
    return screen<TestRoute.Home> { _ -> }
}

fun makeRegisteredScreens(): Screens {
    return Screens(setOf(makeHomeScreen(), makePickerScreen()))
}

fun makeExplainedScreens(): Screens {
    return Screens(
        factories = setOf(makeHomeScreen()),
        missingMessageFunction = { route -> "Экран ${route::class.simpleName} не подключён к приложению" },
    )
}

fun makeScreensPickedResult(): TestResult {
    return TestResult.Picked(id = ITEM_KEY)
}

fun makeScreensItemRoute(): TestRoute {
    return TestRoute.Item(id = ITEM_KEY)
}

fun makePickedResultSerializer(): KSerializer<TestResult.Picked> {
    return serializer<TestResult.Picked>()
}
