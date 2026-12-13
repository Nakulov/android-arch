package io.github.nakulov.strata.navigation.tree

import io.github.nakulov.strata.navigation.TestResult
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.screen.ResultType
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen

const val CODEC_ITEM_KEY = 7L
const val CODEC_JSON =
    """{"root":[{"id":"home","route":{"type":"home"},"result":{"type":"picked","id":7}},""" +
        """{"id":"picker","route":{"type":"picker"}}]}"""

fun makeCodecScreens(): Screens {
    return Screens(
        setOf(
            screen<TestRoute.Home> { _ -> },
            screen<TestRoute.Picker>(result = ResultType.of<TestResult>()) { _ -> },
        ),
    )
}

fun makeCodecState(): NavigationState {
    return NavigationState(
        root = listOf(
            StackEntry(
                id = "home",
                route = TestRoute.Home,
                result = TestResult.Picked(id = CODEC_ITEM_KEY),
            ),
            StackEntry(id = "picker", route = TestRoute.Picker),
        ),
    )
}
