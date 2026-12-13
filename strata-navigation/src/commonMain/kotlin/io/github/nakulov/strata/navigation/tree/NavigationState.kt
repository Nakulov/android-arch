package io.github.nakulov.strata.navigation.tree

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private const val EMPTY_ROOT = "Корневой стек пуст: в дереве всегда есть экран"
private const val STACK_GONE = "Стека команды нет в дереве: контейнер снят раньше в той же Sequence"

/**
 * Дерево навигации: корневой стек [root], у записи-контейнера — стеки вкладок. Верх стека — последняя запись.
 * Дерево меняет только держатель — командами.
 */
@Serializable
public data class NavigationState(
    @SerialName("root")
    public val root: List<StackEntry>,
) {

    init {
        require(root.isNotEmpty()) { EMPTY_ROOT }
    }

    internal fun findEntry(entryId: String): StackEntry? {
        return findEntryIn(root, entryId)
    }

    internal fun findLocation(entryId: String): EntryLocation? {
        return findLocationIn(
            entries = root,
            address = StackAddress.Root,
            isStackTopmost = true,
            entryId = entryId,
        )
    }

    internal fun findParentAddress(address: StackAddress): StackAddress? {
        return when (address) {
            is StackAddress.Root -> null

            is StackAddress.Tab -> findLocation(address.containerId)
                ?.address
        }
    }

    internal fun getStack(address: StackAddress): List<StackEntry> {
        return when (address) {
            is StackAddress.Root -> root

            is StackAddress.Tab -> requireContainer(address.containerId)
                .requireTab(address.tab)
                .entries
        }
    }

    internal fun withStack(address: StackAddress, entries: List<StackEntry>): NavigationState {
        return when (address) {
            is StackAddress.Root -> copy(root = entries)

            is StackAddress.Tab -> {
                val container = requireContainer(address.containerId)
                    .withTabEntries(address.tab, entries)
                withEntry(address.containerId) { entry -> entry.copy(container = container) }
            }
        }
    }

    internal fun withEntry(entryId: String, transformFunction: (StackEntry) -> StackEntry): NavigationState {
        return copy(root = transformIn(root, entryId, transformFunction))
    }

    internal fun findActivePath(): List<StackAddress> {
        return listOf(StackAddress.Root) + findActiveTabs(root.last())
    }

    internal fun getVisibleEntries(): List<StackEntry> {
        return flattenVisible(root)
    }

    private fun requireContainer(entryId: String): EntryContainer {
        val container = findEntry(entryId)
            ?.container
        return checkNotNull(container) { STACK_GONE }
    }
}

private fun findEntryIn(entries: List<StackEntry>, entryId: String): StackEntry? {
    return entries.firstNotNullOfOrNull { entry ->
        if (entry.id == entryId) {
            entry
        } else {
            findEntryInContainer(entry.container, entryId)
        }
    }
}

private fun findEntryInContainer(container: EntryContainer?, entryId: String): StackEntry? {
    return container?.tabs
        ?.firstNotNullOfOrNull { tab -> findEntryIn(tab.entries, entryId) }
}

private fun findLocationIn(
    entries: List<StackEntry>,
    address: StackAddress,
    isStackTopmost: Boolean,
    entryId: String,
): EntryLocation? {
    val topId = entries.last()
        .id
    return entries.firstNotNullOfOrNull { entry ->
        val isTopmost = isStackTopmost && entry.id == topId
        if (entry.id == entryId) {
            EntryLocation(address = address, isTopmost = isTopmost)
        } else {
            findLocationInContainer(
                entry = entry,
                isEntryTopmost = isTopmost,
                entryId = entryId,
            )
        }
    }
}

private fun findLocationInContainer(
    entry: StackEntry,
    isEntryTopmost: Boolean,
    entryId: String,
): EntryLocation? {
    val container = entry.container ?: return null
    val tabs = container.tabs
    return tabs.firstNotNullOfOrNull { tab ->
        findLocationIn(
            entries = tab.entries,
            address = StackAddress.Tab(containerId = entry.id, tab = tab.tab),
            isStackTopmost = isEntryTopmost,
            entryId = entryId,
        )
    }
}

private fun transformIn(
    entries: List<StackEntry>,
    entryId: String,
    transformFunction: (StackEntry) -> StackEntry,
): List<StackEntry> {
    return entries.map { entry ->
        if (entry.id == entryId) {
            transformFunction(entry)
        } else {
            val container = entry.container
                ?.let { value ->
                    transformInContainer(
                        value,
                        entryId,
                        transformFunction,
                    )
                }
            entry.copy(container = container)
        }
    }
}

private fun transformInContainer(
    container: EntryContainer,
    entryId: String,
    transformFunction: (StackEntry) -> StackEntry,
): EntryContainer {
    val tabs = container.tabs
    return container.copy(
        tabs = tabs.map { tab ->
            tab.copy(
                entries = transformIn(
                    tab.entries,
                    entryId,
                    transformFunction,
                ),
            )
        },
    )
}

private fun findActiveTabs(top: StackEntry): List<StackAddress> {
    val container = top.container ?: return emptyList()
    val tab = StackAddress.Tab(containerId = top.id, tab = container.activeTab)
    val activeEntries = container.getActiveEntries()
    return listOf(tab) + findActiveTabs(activeEntries.last())
}

private fun flattenVisible(entries: List<StackEntry>): List<StackEntry> {
    return entries.flatMap { entry ->
        val container = entry.container
        container?.let { value -> flattenVisible(value.getActiveEntries()) } ?: listOf(entry)
    }
}
