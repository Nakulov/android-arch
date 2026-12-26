package io.github.nakulov.strata.navigation.tree

// Рекурсивный обход записей: корневой стек и стеки записей-контейнеров. Состояния у обхода нет —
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
                findContainerPathInStacks(entry, entryId)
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

    fun findActiveStacks(top: StackEntry): List<StackAddress> {
        val container = top.container ?: return emptyList()
        val address = StackAddress.Container(containerId = top.id, startRoute = container.activeStack)
        val activeEntries = container.getActiveEntries()
        return listOf(address) + findActiveStacks(activeEntries.last())
    }

    fun flattenVisible(entries: List<StackEntry>): List<StackEntry> {
        return entries.flatMap { entry ->
            val container = entry.container
            container?.let { value -> flattenVisible(value.getActiveEntries()) } ?: listOf(entry)
        }
    }

    fun flattenAll(entries: List<StackEntry>): List<StackEntry> {
        return entries.flatMap { entry ->
            val stacks = entry.container
                ?.stacks
                .orEmpty()
            val innerEntries = stacks.flatMap { stack -> flattenAll(stack.entries) }
            listOf(entry) + innerEntries
        }
    }

    private fun findEntryInContainer(container: EntryContainer?, entryId: String): StackEntry? {
        return container?.stacks
            ?.firstNotNullOfOrNull { stack -> findEntryIn(stack.entries, entryId) }
    }

    private fun findContainerPathInStacks(entry: StackEntry, entryId: String): List<StackEntry>? {
        val stacks = entry.container
            ?.stacks
            ?: return null
        val innerPath = stacks.firstNotNullOfOrNull { stack -> findContainerPathIn(stack.entries, entryId) }
        return innerPath?.let { path -> listOf(entry) + path }
    }

    private fun findLocationInContainer(
        entry: StackEntry,
        isEntryTopmost: Boolean,
        entryId: String,
    ): EntryLocation? {
        val container = entry.container ?: return null
        val stacks = container.stacks
        return stacks.firstNotNullOfOrNull { stack ->
            findLocationIn(
                entries = stack.entries,
                address = StackAddress.Container(containerId = entry.id, startRoute = stack.startRoute),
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
        val stacks = container.stacks
        return container.copy(
            stacks = stacks.map { stack ->
                stack.copy(
                    entries = transformIn(
                        stack.entries,
                        entryId,
                        transformFunction,
                    ),
                )
            },
        )
    }
}
