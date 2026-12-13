package io.github.nakulov.strata.navigation.tree

// Дерево и адрес — вместе: решатели читают и правят стек одной парой аргументов.
internal data class StackTarget(
    val state: NavigationState,
    val address: StackAddress,
) {

    val entries: List<StackEntry>
        get() = state.getStack(address)

    fun withEntries(entries: List<StackEntry>): NavigationState {
        return state.withStack(address, entries)
    }
}
