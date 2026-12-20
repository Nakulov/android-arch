package io.github.nakulov.strata.navigation.host.saving

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.savedstate.compose.LocalSavedStateRegistryOwner
import io.github.nakulov.strata.navigation.Route

// Даёт записи-контейнеру её хранилище сохранённого состояния. remember: закрытый контейнер уходит из containerStates
// сразу, а его сцена ещё доигрывает анимацию.
internal fun createContainerStateDecorator(containerStates: ContainerStates): NavEntryDecorator<Route> {
    return NavEntryDecorator { entry ->
        val state = remember { containerStates.require(entry.contentKey) }
        CompositionLocalProvider(LocalSavedStateRegistryOwner provides state.registryOwner) {
            entry.Content()
        }
    }
}
