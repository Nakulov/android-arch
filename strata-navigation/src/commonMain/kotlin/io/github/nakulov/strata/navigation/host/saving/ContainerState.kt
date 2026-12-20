package io.github.nakulov.strata.navigation.host.saving

import androidx.savedstate.SavedStateRegistryOwner

// Хранилище сохранённого состояния одной записи-контейнера: живёт в хосте, пока контейнер в дереве, поэтому одно на
// обе сцены перехода.
internal class ContainerState(
    val registryOwner: SavedStateRegistryOwner,
)
