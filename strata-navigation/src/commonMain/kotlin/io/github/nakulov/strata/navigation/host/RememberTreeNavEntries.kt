package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.tree.NavigationState

// Декораторы Nav3 очищают ViewModel и rememberSaveable записи, ушедшей из их списка, — поэтому в список идут все
// записи дерева, а не только видимые: фоновая вкладка живёт, пока она в дереве. Записям-контейнерам — только
// ViewModel: оболочка контейнера при переходе рисуется в двух сценах сразу, а SaveableStateProvider по одному
// ключу дважды падает.
@Composable
internal fun rememberTreeNavEntries(state: NavigationState, entryFactory: HostEntryFactory): List<NavEntry<Route>> {
    val allEntries = state.getAllEntries()
    val screenEntries = remember(allEntries) {
        allEntries.filter { entry -> entry.container == null }
            .map { entry -> entryFactory.createNavEntry(entry) }
    }
    val containerEntries = remember(allEntries) {
        allEntries.filter { entry -> entry.container != null }
            .map { entry -> entryFactory.createNavEntry(entry) }
    }
    val viewModelDecorator = rememberViewModelStoreNavEntryDecorator<Route>()
    val decoratedScreens = rememberDecoratedNavEntries(
        entries = screenEntries,
        entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator(), viewModelDecorator),
    )
    val decoratedContainers = rememberDecoratedNavEntries(
        entries = containerEntries,
        entryDecorators = listOf(viewModelDecorator),
    )
    return decoratedScreens + decoratedContainers
}
