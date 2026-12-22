package io.github.nakulov.strata.navigation.host.transition

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.INNER_FEED_ID
import io.github.nakulov.strata.navigation.ITEM_ID
import io.github.nakulov.strata.navigation.ITEM_KEY
import io.github.nakulov.strata.navigation.PICKER_ID
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.makeCoveredTreeState
import io.github.nakulov.strata.navigation.makeFeedEntry
import io.github.nakulov.strata.navigation.makeHomeOnlyState
import io.github.nakulov.strata.navigation.makeItemEntry
import io.github.nakulov.strata.navigation.makeNestedTreeState
import io.github.nakulov.strata.navigation.makeTabState
import io.github.nakulov.strata.navigation.makeTreeState
import io.kotest.core.spec.style.BehaviorSpec

class EntrySnapshotSpec : BehaviorSpec({
    val itemSnapshot = EntrySnapshot(state = makeTreeState(), entryId = ITEM_ID)

    withGivens(
        nameFn = { case -> "чего нет в другом дереве: ${case.arg1}" },
        case(
            arg1 = "контейнера с экраном",
            arg2 = itemSnapshot,
            arg3 = makeHomeOnlyState(),
            arg4 = TestRoute.Tabs,
        ),
        case(
            arg1 = "экрана в контейнере",
            arg2 = itemSnapshot,
            arg3 = makeTabState(listOf(makeFeedEntry()), TestRoute.Feed),
            arg4 = TestRoute.Item(id = ITEM_KEY),
        ),
        case(
            arg1 = "вложенного контейнера — он, а не его экран",
            arg2 = EntrySnapshot(state = makeNestedTreeState(), entryId = INNER_FEED_ID),
            arg3 = makeTreeState(),
            arg4 = TestRoute.Tabs,
        ),
        case(
            arg1 = "экрана корня",
            arg2 = EntrySnapshot(state = makeCoveredTreeState(), entryId = PICKER_ID),
            arg3 = makeTreeState(),
            arg4 = TestRoute.Picker,
        ),
        case(
            arg1 = "ничего — дерево то же",
            arg2 = itemSnapshot,
            arg3 = makeTreeState(),
            arg4 = null,
        ),
        case(
            arg1 = "ничего — экран на фоновой вкладке",
            arg2 = itemSnapshot,
            arg3 = makeTabState(listOf(makeFeedEntry(), makeItemEntry()), TestRoute.Profile),
            arg4 = null,
        ),
    ) { name, snapshot, otherState, expected ->
        shouldReturnTest<Route?>(expected, options = TestOptions(name)) {
            snapshot.findRouteMissingIn(otherState)
        }
    }
})
