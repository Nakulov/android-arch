package io.github.nakulov.strata.navigation.tree

import io.github.nakulov.strata.navigation.HOME_ID
import io.github.nakulov.strata.navigation.ITEM_KEY
import io.github.nakulov.strata.navigation.TestResult
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.screen.ResultType
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen

const val CODEC_RESOURCE = "codec/state.json"
const val CODEC_TABS_RESOURCE = "codec/tabs_state.json"

fun makeCodecScreens(): Screens {
    return Screens(
        setOf(
            screen<TestRoute.Home> { _ -> },
            screen<TestRoute.Item> { _ -> },
            screen<TestRoute.Picker>(result = ResultType.of<TestResult>()) { _ -> },
            screen<TestRoute.Tabs> { _ -> },
            screen<TestRoute.Feed> { _ -> },
            screen<TestRoute.Profile> { _ -> },
        ),
    )
}

fun makeCodecState(): NavigationState {
    return NavigationState(
        root = listOf(
            StackEntry(
                id = HOME_ID,
                route = TestRoute.Home,
                result = TestResult.Picked(id = ITEM_KEY),
            ),
            StackEntry(id = "picker", route = TestRoute.Picker),
        ),
    )
}
