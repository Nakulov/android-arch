package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.NavEntry
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.navigation.screen.LocalContainerScope
import io.github.nakulov.strata.navigation.tree.EntryContainer
import io.github.nakulov.strata.navigation.tree.StackEntry

// Оболочка одного контейнера: запись-контейнер рисуется под своей областью — вкладки и активная из дерева, слот —
// то, что внутри контейнера: следующая оболочка или экран вкладки. shownEntry — запись стека этого контейнера, через
// которую виден экран: сам экран или вложенный контейнер.
internal class ContainerShell(
    val containerId: String,
    val shownEntry: StackEntry,
    private val entry: NavEntry<Route>,
    private val container: EntryContainer,
) {

    @Composable
    fun Content(shownRoutes: List<Route>, slotAction: @Composable () -> Unit) {
        val scope = ContainerScope(
            containerId = containerId,
            tabs = container.tabs.map { stack -> stack.tab },
            activeTab = container.activeTab,
            shownRoutes = shownRoutes,
            contentAction = slotAction,
        )
        CompositionLocalProvider(LocalContainerScope provides scope) {
            entry.Content()
        }
    }
}
