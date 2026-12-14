package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.NavEntry
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.navigation.screen.LocalContainerScope
import io.github.nakulov.strata.navigation.tree.EntryContainer

// Оболочка одного контейнера: запись-контейнер рисуется под своей областью — вкладки и активная из дерева, слот —
// то, что внутри контейнера: следующая оболочка или экран вкладки.
internal class ContainerShell(
    private val entry: NavEntry<Route>,
    private val containerId: String,
    private val container: EntryContainer,
) {

    @Composable
    fun Content(slotAction: @Composable () -> Unit) {
        val scope = ContainerScope(
            containerId = containerId,
            tabs = container.tabs.map { stack -> stack.tab },
            activeTab = container.activeTab,
            contentAction = slotAction,
        )
        CompositionLocalProvider(LocalContainerScope provides scope) {
            entry.Content()
        }
    }
}
