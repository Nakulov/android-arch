package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.navigation3.runtime.NavEntry
import androidx.savedstate.compose.LocalSavedStateRegistryOwner
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.navigation.screen.LocalContainerScope
import io.github.nakulov.strata.navigation.tree.EntryContainer
import io.github.nakulov.strata.navigation.tree.StackEntry

// Оболочка одного контейнера: запись-контейнер рисуется под своей областью — стеки и активный из дерева, слот —
// то, что внутри контейнера: следующая оболочка или экран стека. shownEntry — запись стека этого контейнера, через
// которую виден экран: сам экран или вложенный контейнер. Слот получает хранилища, которые были снаружи оболочки:
// состояние раскладки вокруг экранов — не состояние оболочки.
internal class ContainerShell(
    val containerId: String,
    val shownEntry: StackEntry,
    private val entry: NavEntry<Route>,
    private val container: EntryContainer,
) {

    @Composable
    fun Content(shownRoutes: List<Route>, slotAction: @Composable () -> Unit) {
        val outerRegistry = LocalSaveableStateRegistry.current
        val outerRegistryOwner = LocalSavedStateRegistryOwner.current
        val scope = ContainerScope(
            containerId = containerId,
            stacks = container.stacks
                .map { stack -> stack.startRoute },
            activeStack = container.activeStack,
            shownRoutes = shownRoutes,
            contentAction = {
                CompositionLocalProvider(
                    LocalSaveableStateRegistry provides outerRegistry,
                    LocalSavedStateRegistryOwner provides outerRegistryOwner,
                    content = slotAction,
                )
            },
        )
        CompositionLocalProvider(LocalContainerScope provides scope) {
            entry.Content()
        }
    }
}
