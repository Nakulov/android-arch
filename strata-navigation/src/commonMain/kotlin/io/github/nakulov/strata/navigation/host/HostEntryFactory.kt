package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.metadata
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.host.transition.EntrySnapshot
import io.github.nakulov.strata.navigation.host.transition.EntrySnapshotKey
import io.github.nakulov.strata.navigation.screen.LocalEntryCloseConsumer
import io.github.nakulov.strata.navigation.screen.LocalParentStoreOwner
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackEntry

private const val NO_ENTRY_OWNER = "Нет хранилища записи-контейнера: запись не обёрнута декоратором ViewModel Nav3"

// Ключ Nav3 — маршрут, contentKey — id записи: равные маршруты — разные записи со своими ViewModel и
// rememberSaveable. Результат в ключ не входит — его появление не выглядит для Nav3 новой записью.
// Запись-контейнер пишет своё хранилище в реестр прямо в композиции, а не эффектом: слот с шагом собирается в той
// же композиции позже и уже находит его.
internal class HostEntryFactory(
    private val holder: NavigationHolder,
    private val containerOwners: ContainerOwners,
) {

    fun createNavEntry(entry: StackEntry, state: NavigationState): NavEntry<Route> {
        val screens = holder.screens
        val factory = screens.requireFactory(entry.route)
        val presentation = factory.presentation
        val navigator = holder.createNavigator(entry.id)
        val receiver = holder.createResultReceiver(entry.id)
        val closeConsumer = holder.createEntryCloseConsumer(entry.id)
        val parentOwner = containerOwners.createParentOwner(findNearestContainerId(state, entry.id))
        val routesAbove = state.getRoutesAbove(entry.id)
        val hostMetadata = metadata {
            put(NavigatorKey, navigator)
            put(StackKey, state.requireAddress(entry.id))
            put(EntrySnapshotKey, EntrySnapshot(state = state, entryId = entry.id))
        }
        val isContainer = entry.container != null
        return NavEntry(
            key = entry.route,
            contentKey = entry.id,
            metadata = presentation.metadata + hostMetadata,
        ) { route ->
            if (isContainer) {
                containerOwners.register(entry.id, requireEntryOwner())
            }
            CompositionLocalProvider(
                LocalNavigator provides navigator,
                LocalResultReceiver provides receiver,
                LocalEntryCloseConsumer provides closeConsumer,
                LocalParentStoreOwner provides parentOwner,
                LocalRoutesAbove provides routesAbove,
            ) {
                factory.RouteContent(route)
            }
        }
    }

    private fun findNearestContainerId(state: NavigationState, entryId: String): String? {
        return state.getContainerPath(entryId)
            .lastOrNull()
            ?.id
    }

    @Composable
    private fun requireEntryOwner(): ViewModelStoreOwner {
        return checkNotNull(LocalViewModelStoreOwner.current) { NO_ENTRY_OWNER }
    }
}
