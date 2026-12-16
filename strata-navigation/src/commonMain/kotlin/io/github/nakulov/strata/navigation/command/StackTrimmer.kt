package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.tree.StackEntry
import io.github.nakulov.strata.navigation.tree.StackTarget

// Готовит стек для OnSelf: снимает записи над источником. Равную запись оставляет только ради Push, который сам её
// переиспользует (PopTo, MoveToTop): PushReducer находит её на вершине и не создаёт новую.
internal class StackTrimmer {

    fun trimAbove(
        target: StackTarget,
        entryId: String,
        command: NavigationCommand.StackCommand,
    ): StackTarget {
        val entries = target.entries
        val keptCount = entries.indexOfFirst { entry -> entry.id == entryId } + 1
        val reusedEntry = findReusedEntry(entries.drop(keptCount), command)
        val kept = entries.take(keptCount) + listOfNotNull(reusedEntry)
        return target.copy(state = target.withEntries(kept))
    }

    private fun findReusedEntry(entriesAbove: List<StackEntry>, command: NavigationCommand.StackCommand): StackEntry? {
        if (command !is NavigationCommand.Push || command.ifExists == IfExists.Add) return null
        return entriesAbove.lastOrNull { entry -> entry.route == command.route }
    }
}
