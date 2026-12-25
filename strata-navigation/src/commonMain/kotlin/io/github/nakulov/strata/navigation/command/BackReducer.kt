package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackAddress
import io.github.nakulov.strata.navigation.tree.StackTarget

private const val BACK_AT_ROOT = "«Назад» на корне: снимать нечего — решает платформа"
private const val CONTAINER_GONE = "Контейнера активного пути нет в дереве"

// От самого глубокого стека активного пути вверх: снять верхнюю запись, с корня нестартовой вкладки — на стартовую,
// иначе — уровнем выше; на корне — отказ, «назад» решает платформа.
internal class BackReducer(
    private val popReducer: PopReducer,
) {

    fun back(state: NavigationState): Reduction {
        val reduction = state.findActivePath()
            .asReversed()
            .firstNotNullOfOrNull { address -> reduceBackAt(StackTarget(state = state, address = address)) }
        return reduction ?: Reduction.Rejected(warning = BACK_AT_ROOT)
    }

    private fun reduceBackAt(target: StackTarget): Reduction? {
        val entries = target.entries
        val address = target.address
        return when {
            entries.size > 1 -> popReducer.pop(target, result = null)
            address is StackAddress.Tab -> selectStartTab(target.state, address)
            else -> null
        }
    }

    private fun selectStartTab(state: NavigationState, address: StackAddress.Tab): Reduction? {
        val entry = checkNotNull(state.findEntry(address.containerId)) { CONTAINER_GONE }
        val container = checkNotNull(entry.container) { CONTAINER_GONE }
        val startTab = container.stacks
            .first()
            .startRoute
        if (address.tab == startTab) return null
        val selected = container.copy(activeStack = startTab)
        return Reduction.Applied(state = state.withEntry(entry.id) { current -> current.copy(container = selected) })
    }
}
