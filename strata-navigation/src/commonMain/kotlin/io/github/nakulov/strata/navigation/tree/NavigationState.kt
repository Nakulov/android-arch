package io.github.nakulov.strata.navigation.tree

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private const val EMPTY_ROOT = "Корневой стек пуст: в дереве всегда есть экран"
private const val STACK_GONE = "Стека команды нет в дереве: контейнер снят раньше в той же Sequence"
private const val ENTRY_GONE = "Записи нет в дереве: "

/**
 * Дерево навигации: все открытые экраны окна. У экрана-контейнера внутри есть свои стеки, поэтому это дерево, а не
 * список.
 *
 * ### Когда
 * Дерево читают, чтобы узнать, что открыто: для аналитики или отладки. Меняют его только команды.
 *
 * @property root корневой стек снизу вверх; последняя запись — верхний экран
 * @property hostResult результат экрана, открытого командой `Push` держателя, который владелец держателя (Activity
 * или окно) ещё не забрал; `null` — результата нет
 * @throws IllegalArgumentException если [root] пуст
 */
@Serializable
public data class NavigationState(
    @SerialName("root")
    public val root: List<StackEntry>,
    @SerialName("hostResult")
    public val hostResult: NavigationResult? = null,
) {

    init {
        require(root.isNotEmpty()) { EMPTY_ROOT }
    }

    internal fun findEntry(entryId: String): StackEntry? {
        return EntryTreeWalker.findEntryIn(root, entryId)
    }

    internal fun findLocation(entryId: String): EntryLocation? {
        return EntryTreeWalker.findLocationIn(
            entries = root,
            address = StackAddress.Root,
            isStackTopmost = true,
            entryId = entryId,
        )
    }

    internal fun findParentAddress(address: StackAddress): StackAddress? {
        return when (address) {
            is StackAddress.Root -> null

            is StackAddress.Container -> findLocation(address.containerId)
                ?.address
        }
    }

    internal fun getStack(address: StackAddress): List<StackEntry> {
        return when (address) {
            is StackAddress.Root -> root

            is StackAddress.Container -> requireContainer(address.containerId)
                .requireStack(address.startRoute)
                .entries
        }
    }

    internal fun withStack(address: StackAddress, entries: List<StackEntry>): NavigationState {
        return when (address) {
            is StackAddress.Root -> copy(root = entries)

            is StackAddress.Container -> {
                val container = requireContainer(address.containerId)
                    .withStackEntries(address.startRoute, entries)
                withEntry(address.containerId) { entry -> entry.copy(container = container) }
            }
        }
    }

    internal fun withEntry(entryId: String, transformFunction: (StackEntry) -> StackEntry): NavigationState {
        return copy(root = EntryTreeWalker.transformIn(root, entryId, transformFunction))
    }

    internal fun findActivePath(): List<StackAddress> {
        return listOf(StackAddress.Root) + EntryTreeWalker.findActiveStacks(root.last())
    }

    internal fun getVisibleEntries(): List<StackEntry> {
        return EntryTreeWalker.flattenVisible(root)
    }

    internal fun getAllEntries(): List<StackEntry> {
        return EntryTreeWalker.flattenAll(root)
    }

    // Записи-контейнеры, в стеках которых лежит запись, — от внешнего к внутреннему; записи нет в дереве — пусто.
    internal fun getContainerPath(entryId: String): List<StackEntry> {
        return EntryTreeWalker.findContainerPathIn(root, entryId)
            .orEmpty()
    }

    internal fun requireAddress(entryId: String): StackAddress {
        val location = checkNotNull(findLocation(entryId)) { ENTRY_GONE + entryId }
        return location.address
    }

    // Маршруты над записью в её стеке, снизу вверх.
    internal fun getRoutesAbove(entryId: String): List<Route> {
        return getStack(requireAddress(entryId)).takeLastWhile { entry -> entry.id != entryId }
            .map { entry -> entry.route }
    }

    private fun requireContainer(entryId: String): EntryContainer {
        val container = findEntry(entryId)
            ?.container
        return checkNotNull(container) { STACK_GONE }
    }
}
