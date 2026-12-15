package io.github.nakulov.strata.sample.app.desktop

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.windows.WindowsRoute

const val FIRST_WINDOW_ID = 0
const val SECOND_WINDOW_ID = 1
const val THIRD_WINDOW_ID = 2

fun makeTwoWindows(): Map<Int, Route> {
    return mapOf(
        FIRST_WINDOW_ID to WindowsRoute.Page(number = 1),
        SECOND_WINDOW_ID to WindowsRoute.Page(number = 1),
    )
}

fun makeSecondAndThirdWindows(): Map<Int, Route> {
    return mapOf(
        SECOND_WINDOW_ID to WindowsRoute.Page(number = 1),
        THIRD_WINDOW_ID to WindowsRoute.Page(number = 1),
    )
}

fun makeSecondWindowOnly(): Map<Int, Route> {
    return mapOf(SECOND_WINDOW_ID to WindowsRoute.Page(number = 1))
}
