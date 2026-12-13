package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.NavEntry
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.tree.StackEntry

// Ключ Nav3 — маршрут, contentKey — id записи: равные маршруты — разные записи со своими ViewModel и
// rememberSaveable. Результат в ключ не входит — его появление не выглядит для Nav3 новой записью.
internal class HostEntryFactory(
    private val holder: NavigationHolder,
) {

    fun createNavEntry(entry: StackEntry): NavEntry<Route> {
        val screens = holder.screens
        val factory = screens.requireFactory(entry.route)
        val presentation = factory.presentation
        val navigator = holder.createNavigator(entry.id)
        val receiver = holder.createResultReceiver(entry.id)
        return NavEntry(
            key = entry.route,
            contentKey = entry.id,
            metadata = presentation.metadata,
        ) { route ->
            CompositionLocalProvider(
                LocalNavigator provides navigator,
                LocalResultReceiver provides receiver,
            ) {
                factory.RouteContent(route)
            }
        }
    }
}
