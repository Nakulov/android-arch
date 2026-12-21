package io.github.nakulov.strata.navigation.host.saving

import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.savedstate.SavedStateRegistryOwner

// Хранилище сохранённого состояния одной записи-контейнера: живёт в хосте, пока контейнер в дереве, поэтому одно на
// обе сцены перехода. canBeSavedPredicate — проверка типа платформой: несохраняемое значение падает сразу, как у
// экрана.
internal class ContainerState(
    val registryOwner: SavedStateRegistryOwner,
    val shellValues: ShellValues,
    private val canBeSavedPredicate: (Any) -> Boolean,
) {

    fun createSceneRegistry(): SaveableStateRegistry {
        return SaveableStateRegistry(restoredValues = shellValues.getCurrent(), canBeSaved = canBeSavedPredicate)
    }
}
