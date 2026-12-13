package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.tree.EntryContainer
import io.github.nakulov.strata.navigation.tree.StackEntry
import io.github.nakulov.strata.navigation.tree.TabStack

const val FACTORY_FIRST_ID = "first"
const val FACTORY_SECOND_ID = "second"
const val FACTORY_THIRD_ID = "third"

fun makeFactoryIds(): List<String> {
    return listOf(
        FACTORY_FIRST_ID,
        FACTORY_SECOND_ID,
        FACTORY_THIRD_ID,
    )
}

fun makeFactoryTabs(): List<TestRoute> {
    return listOf(TestRoute.Feed, TestRoute.Profile)
}

fun makeFactoryHomeEntry(): StackEntry {
    return StackEntry(id = FACTORY_FIRST_ID, route = TestRoute.Home)
}

fun makeFactoryTabsEntry(): StackEntry {
    return StackEntry(
        id = FACTORY_FIRST_ID,
        route = TestRoute.Tabs,
        container = EntryContainer(
            tabs = listOf(
                TabStack(
                    tab = TestRoute.Feed,
                    entries = listOf(StackEntry(id = FACTORY_SECOND_ID, route = TestRoute.Feed)),
                ),
                TabStack(
                    tab = TestRoute.Profile,
                    entries = listOf(StackEntry(id = FACTORY_THIRD_ID, route = TestRoute.Profile)),
                ),
            ),
            activeTab = TestRoute.Feed,
        ),
    )
}
