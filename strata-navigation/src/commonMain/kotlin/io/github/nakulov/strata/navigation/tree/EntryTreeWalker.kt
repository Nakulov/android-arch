package io.github.nakulov.strata.navigation.tree

// Рекурсивный обход записей: корневой стек и стеки вкладок записей-контейнеров. Состояния у обхода нет —
// NavigationState держит только дерево и его публичные операции.
internal object EntryTreeWalker {

    fun findEntryIn(entries: List<StackEntry>, entryId: String): StackEntry? {
        return entries.firstNotNullOfOrNull { entry ->
            if (entry.id == entryId) {
                entry
            } else {
                findEntryInContainer(entry.container, entryId)
            }
        }
    }

    fun findContainerPathIn(entries: List<StackEntry>, entryId: String): List<StackEntry>? {
        return entries.firstNotNullOfOrNull { entry ->
            if (entry.id == entryId) {
                emptyList()
            } else {
                findContainerPathInTabs(entry, entryId)
            }
        }
    }

    fun findLocationIn(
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
                EntryLocation(
                    address = address,
                    isTopmost = isTopmost,
                    isStackTopmost = isStackTopmost,
                )
            } else {
                findLocationInContainer(
                    entry = entry,
                    isEntryTopmost = isTopmost,
                    entryId = entryId,
                )
            }
        }
    }

    fun transformIn(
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

    fun findActiveTabs(top: StackEntry): List<StackAddress> {
        val container = top.container ?: return emptyList()
        val tab = StackAddress.Tab(containerId = top.id, tab = container.activeTab)
        val activeEntries = container.getActiveEntries()
        return listOf(tab) + findActiveTabs(activeEntries.last())
    }

    fun flattenVisible(entries: List<StackEntry>): List<StackEntry> {
        return entries.flatMap { entry ->
            val container = entry.container
            container?.let { value -> flattenVisible(value.getActiveEntries()) } ?: listOf(entry)
        }
    }

    fun flattenAll(entries: List<StackEntry>): List<StackEntry> {
        return entries.flatMap { entry ->
            val tabs = entry.container
                ?.tabs
                .orEmpty()
            val tabEntries = tabs.flatMap { tab -> flattenAll(tab.entries) }
            listOf(entry) + tabEntries
        }
    }

    private fun findEntryInContainer(container: EntryContainer?, entryId: String): StackEntry? {
        return container?.tabs
            ?.firstNotNullOfOrNull { tab -> findEntryIn(tab.entries, entryId) }
    }

    private fun findContainerPathInTabs(entry: StackEntry, entryId: String): List<StackEntry>? {
        val tabs = entry.container?.tabs ?: return null
        val innerPath = tabs.firstNotNullOfOrNull { tab -> findContainerPathIn(tab.entries, entryId) }
        return innerPath?.let { path -> listOf(entry) + path }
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
}
