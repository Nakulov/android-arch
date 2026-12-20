package io.github.nakulov.strata.navigation.host.saving

import androidx.compose.runtime.saveable.SaveableStateHolder

private const val NO_CONTAINER_STATE = "Нет сохранённого состояния контейнера: записи-контейнера нет в дереве — "

// Состояния контейнеров дерева по id записи. Карта не snapshot: пишется и читается в композиции, перекомпозицию не
// вызывает, как у ContainerOwners.
internal class ContainerStates(
    private val stateHolder: SaveableStateHolder,
) {

    // Ключ — Any: декоратор берёт его из entry.contentKey, а SaveableStateHolder ключует состояния тоже по Any.
    private val statesById = mutableMapOf<Any, ContainerState>()

    fun register(containerId: Any, state: ContainerState) {
        statesById[containerId] = state
    }

    fun require(containerId: Any): ContainerState {
        return checkNotNull(statesById[containerId]) { NO_CONTAINER_STATE + containerId }
    }

    // Ключи — из stateHolder, а не из карты: после убийства процесса в нём есть и ещё не показанные контейнеры.
    fun retain(containerIds: Set<Any>) {
        statesById.keys.retainAll(containerIds)
        stateHolder.keys.filter { containerId -> containerId !in containerIds }
            .forEach { containerId -> stateHolder.removeState(containerId) }
    }
}
