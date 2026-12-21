package io.github.nakulov.strata.navigation.host.saving

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.savedstate.compose.LocalSavedStateRegistryOwner

private const val NO_REGISTRY = "Нет SaveableStateRegistry: состояние контейнера создаётся внутри SaveableStateProvider"

// Вызывается внутри SaveableStateProvider контейнера: значения оболочки сохраняются в его реестр одним значением.
@Composable
internal fun rememberContainerState(): ContainerState {
    val registryOwner = LocalSavedStateRegistryOwner.current
    val registry = checkNotNull(LocalSaveableStateRegistry.current) { NO_REGISTRY }
    val shellValues = rememberSaveable(saver = ShellValues.saver) { ShellValues(savedValues = emptyMap()) }
    return remember(registryOwner, registry, shellValues) {
        ContainerState(
            registryOwner,
            shellValues,
            canBeSavedPredicate = { value -> registry.canBeSaved(value) },
        )
    }
}
