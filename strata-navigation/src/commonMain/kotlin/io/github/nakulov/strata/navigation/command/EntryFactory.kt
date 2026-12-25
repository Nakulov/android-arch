package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.tree.ContainerStack
import io.github.nakulov.strata.navigation.tree.EntryContainer
import io.github.nakulov.strata.navigation.tree.StackEntry

// У контейнера сразу создаются все стеки с первым экраном каждого: стек не пустеет, стартовый — первый.
// idSupplier — id новой записи: в работе случайный UUID, в тестах заданный.
internal class EntryFactory(
    private val screens: Screens,
    private val idSupplier: () -> String,
) {

    fun createEntry(route: Route): StackEntry {
        val startRoutes = screens.findStacks(route)
        return StackEntry(
            id = idSupplier(),
            route = route,
            container = startRoutes?.let { routes -> createContainer(routes) },
        )
    }

    private fun createContainer(startRoutes: List<Route>): EntryContainer {
        return EntryContainer(
            stacks = startRoutes.map { startRoute ->
                ContainerStack(startRoute = startRoute, entries = listOf(createEntry(startRoute)))
            },
            activeStack = startRoutes.first(),
        )
    }
}
