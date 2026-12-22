package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.screen.OutsidePresentation
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.tree.StackEntry
import io.github.nakulov.strata.navigation.tree.StackTarget

private const val EMPTY_NEW_STACK = "NewStack без маршрутов: стек не бывает пустым"
private const val OUTSIDE_REPLACED =
    "Replace на чужую Activity: её запись кладёт только Push — над экраном, который ждёт ответ"
private const val OUTSIDE_NEW_STACK =
    "NewStack с чужой Activity: её запись кладёт только Push — над экраном, который ждёт ответ"

// Команды, которые кладут записи; новая запись — всегда из EntryFactory, со своим id и ViewModel.
internal class PushReducer(
    private val entryFactory: EntryFactory,
    private val screens: Screens,
) {

    fun push(target: StackTarget, command: NavigationCommand.Push): Reduction {
        val pushed = createPushedEntries(
            target.entries,
            command,
            PopReducer.NOT_FOUND,
        )
        return Reduction.Applied(state = target.withEntries(pushed))
    }

    // OnTop: равная запись ищется только над границей — источником или его контейнером. Открытая командой запись
    // всегда последняя (новая, оставшаяся при PopTo, перенесённая при MoveToTop) — она и получает ссылку.
    fun pushAbove(
        target: StackTarget,
        command: NavigationCommand.Push,
        boundaryIndex: Int,
        openerId: String,
    ): Reduction {
        val pushed = createPushedEntries(
            target.entries,
            command,
            boundaryIndex,
        )
        val opened = pushed.last()
            .copy(openerId = openerId)
        return Reduction.Applied(state = target.withEntries(pushed.dropLast(n = 1) + opened))
    }

    fun replace(target: StackTarget, command: NavigationCommand.Replace): Reduction {
        check(!isOutside(command.route)) { OUTSIDE_REPLACED }
        val entries = target.entries
        // Новая запись занимает место заменённой в потоке: результат получит тот же открывший.
        val created = entryFactory.createEntry(command.route)
            .copy(openerId = entries.last().openerId)
        val replaced = entries.dropLast(n = 1) + created
        return Reduction.Applied(state = target.withEntries(replaced))
    }

    fun newStack(target: StackTarget, command: NavigationCommand.NewStack): Reduction {
        val routes = command.routes
        require(routes.isNotEmpty()) { EMPTY_NEW_STACK }
        check(routes.none { route -> isOutside(route) }) { OUTSIDE_NEW_STACK }
        val entries = routes.map { route -> entryFactory.createEntry(route) }
        return Reduction.Applied(state = target.withEntries(entries))
    }

    // Запись чужой Activity ждёт ответа для экрана под ней: Replace и NewStack её бы осиротили.
    private fun isOutside(route: Route): Boolean {
        return screens.requireFactory(route)
            .presentation is OutsidePresentation
    }

    private fun createPushedEntries(
        entries: List<StackEntry>,
        command: NavigationCommand.Push,
        boundaryIndex: Int,
    ): List<StackEntry> {
        val index = entries.indexOfLast { entry -> entry.route == command.route }
        return if (index > boundaryIndex) {
            pushExisting(
                entries,
                index,
                command,
            )
        } else {
            entries + entryFactory.createEntry(command.route)
        }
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
