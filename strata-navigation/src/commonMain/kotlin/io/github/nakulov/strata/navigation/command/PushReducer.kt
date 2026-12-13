package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.tree.StackEntry
import io.github.nakulov.strata.navigation.tree.StackTarget

private const val NOT_FOUND = -1
private const val EMPTY_NEW_STACK = "NewStack без маршрутов: стек не бывает пустым"

// Команды, которые кладут записи; новая запись — всегда из EntryFactory, со своим id и ViewModel.
internal class PushReducer(
    private val entryFactory: EntryFactory,
) {

    fun push(target: StackTarget, command: NavigationCommand.Push): Reduction {
        val entries = target.entries
        val index = entries.indexOfLast { entry -> entry.route == command.route }
        val pushed = if (index == NOT_FOUND) {
            entries + entryFactory.createEntry(command.route)
        } else {
            pushExisting(
                entries,
                index,
                command,
            )
        }
        return Reduction.Applied(state = target.withEntries(pushed))
    }

    fun replace(target: StackTarget, command: NavigationCommand.Replace): Reduction {
        val entries = target.entries
        val replaced = entries.dropLast(n = 1) + entryFactory.createEntry(command.route)
        return Reduction.Applied(state = target.withEntries(replaced))
    }

    fun newStack(target: StackTarget, command: NavigationCommand.NewStack): Reduction {
        require(command.routes.isNotEmpty()) { EMPTY_NEW_STACK }
        val entries = command.routes.map { route -> entryFactory.createEntry(route) }
        return Reduction.Applied(state = target.withEntries(entries))
    }

    private fun pushExisting(
        entries: List<StackEntry>,
        index: Int,
        command: NavigationCommand.Push,
    ): List<StackEntry> {
        return when (command.ifExists) {
            IfExists.Add -> entries + entryFactory.createEntry(command.route)
            IfExists.PopTo -> entries.take(index + 1)
            IfExists.MoveToTop -> entries.filterIndexed { position, _ -> position != index } + entries[index]
        }
    }
}
