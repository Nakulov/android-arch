package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.tree.EntryContainer
import io.github.nakulov.strata.navigation.tree.StackEntry
import io.github.nakulov.strata.navigation.tree.TabStack

// У контейнера сразу создаются стеки всех вкладок с корнем каждой: вкладка не пустеет, стартовая — первая.
// idSupplier — id новой записи: в работе случайный UUID, в тестах заданный.
internal class EntryFactory(
    private val screens: Screens,
    private val idSupplier: () -> String,
) {

    fun createEntry(route: Route): StackEntry {
        val tabs = screens.findTabs(route)
        return StackEntry(
            id = idSupplier(),
            route = route,
            container = tabs?.let { tabRoutes -> createContainer(tabRoutes) },
        )
    }

    private fun createContainer(tabs: List<Route>): EntryContainer {
        return EntryContainer(
            tabs = tabs.map { tab -> TabStack(tab = tab, entries = listOf(createEntry(tab))) },
            activeTab = tabs.first(),
        )
    }
}
