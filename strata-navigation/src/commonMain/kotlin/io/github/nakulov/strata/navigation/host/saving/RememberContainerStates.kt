package io.github.nakulov.strata.navigation.host.saving

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.savedstate.compose.LocalSavedStateRegistryOwner
import io.github.nakulov.strata.navigation.tree.NavigationState

// Вызывается до NavDisplay: SaveableStateProvider по одному ключу дважды падает, а оболочка при переходе рисуется в
// двух сценах, — поэтому хранилище контейнера создаётся один раз здесь, а сцены берут готовое. Контейнеры — все из
// дерева, а не только видимые: фоновая вкладка сохраняется вместе со своими.
@Composable
internal fun rememberContainerStates(state: NavigationState): ContainerStates {
    val stateHolder = rememberSaveableStateHolder()
    val containerStates = remember(stateHolder) { ContainerStates(stateHolder) }
    val containerIds = state.getAllEntries()
        .filter { entry -> entry.container != null }
        .map { entry -> entry.id }
    containerIds.forEach { containerId ->
        key(containerId) {
            stateHolder.SaveableStateProvider(containerId) {
                containerStates.register(containerId, ContainerState(LocalSavedStateRegistryOwner.current))
            }
        }
    }
    // Эффект — после onDispose ушедшего SaveableStateProvider: тот пишет состояние, эффект его удаляет.
    SideEffect { containerStates.retain(containerIds.toSet()) }
    return containerStates
}
