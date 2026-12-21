package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.host.saving.createContainerStateDecorator
import io.github.nakulov.strata.navigation.host.saving.rememberContainerStates
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackEntry

// Декораторы Nav3 очищают ViewModel и rememberSaveable записи, ушедшей из их списка, — поэтому в список идут все
// записи дерева, а не только видимые: фоновая вкладка живёт, пока она в дереве. Записям-контейнерам
// декоратор rememberSaveable Nav3 не подходит: оболочка при переходе рисуется в двух сценах сразу, а
// SaveableStateProvider по одному ключу дважды падает. Их хранилища — в rememberContainerStates, одно на обе сцены.
// Порядок декораторов важен: ViewModel берёт SavedStateHandle из хранилища, которое дал предыдущий.
@Composable
internal fun rememberTreeNavEntries(state: NavigationState, entryFactory: HostEntryFactory): TreeNavEntries {
    val allEntries = state.getAllEntries()
    val screenEntries = remember(allEntries) {
        allEntries.filter { entry -> entry.container == null }
            .map { entry -> entryFactory.createNavEntry(entry, state) }
    }
    val containerEntries = remember(allEntries) {
        allEntries.filter { entry -> entry.container != null }
            .map { entry -> entryFactory.createNavEntry(entry, state) }
    }
    val viewModelDecorator = rememberViewModelStoreNavEntryDecorator<Route>()
    val containerStates = rememberContainerStates(state)
    val containerStateDecorator = remember(containerStates) { createContainerStateDecorator(containerStates) }
    val decoratedScreens = rememberDecoratedNavEntries(
        entries = screenEntries,
        entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator(), viewModelDecorator),
    )
    val decoratedContainers = rememberDecoratedNavEntries(
        entries = containerEntries,
        entryDecorators = listOf(containerStateDecorator, viewModelDecorator),
    )
    val entriesByContentKey = (decoratedScreens + decoratedContainers).associateBy { entry -> entry.contentKey }
    val visibleEntries = state.getVisibleEntries()
    return TreeNavEntries(
        visibleEntries = visibleEntries.map { entry -> entriesByContentKey.getValue(entry.id) },
        shellsByContentKey = visibleEntries.associate { entry ->
            entry.id to createShells(
                entry,
                state.getContainerPath(entry.id),
                entriesByContentKey,
            )
        },
    )
}

// В пути только записи-контейнеры: let лишь сужает тип container. Под каждым контейнером — следующий в пути, под
// последним — сам экран.
private fun createShells(
    visibleEntry: StackEntry,
    containerPath: List<StackEntry>,
    entriesByContentKey: Map<Any, NavEntry<Route>>,
): List<ContainerShell> {
    val shownEntries = containerPath.drop(n = 1) + visibleEntry
    return containerPath.zip(shownEntries)
        .mapNotNull { (containerEntry, shownEntry) ->
            containerEntry.container?.let { container ->
                ContainerShell(
                    containerId = containerEntry.id,
                    shownEntry = shownEntry,
                    entry = entriesByContentKey.getValue(containerEntry.id),
                    container = container,
                )
            }
        }
}
