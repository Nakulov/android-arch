package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.tree.EntryLocation
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackAddress
import io.github.nakulov.strata.navigation.tree.StackTarget

private const val SOURCE_GONE =
    "Команда от записи, которой нет в дереве: экран ушёл из стека (двойной тап, запоздалая загрузка)"
private const val SOURCE_NOT_ON_TOP =
    "Команда от записи не на вершине своего стека: над экраном открыт другой (диалог, экран)"
private const val SOURCE_STACK_COVERED =
    "OnSelf от записи, стек которой закрыт: над контейнером открыт экран другого стека"
private const val ON_PARENT_AT_ROOT = "OnParent в корневом стеке: у корня нет уровня выше"
private const val ON_CHILD_NOT_CONTAINER =
    "OnChild: на вершине стека не контейнер — стек шагов адресует Router контейнера"
private const val ON_TOP_STACK_COVERED =
    "OnTop от записи, стек которой закрыт: над контейнером открыт экран другого стека"
private const val ON_TOP_ALREADY_OPEN =
    "OnTop от записи, открытый ею экран ещё не закрыт (двойной тап, другая кнопка, запоздалая команда)"
private const val ON_TOP_PARENT_AT_ROOT = "OnTop(stack = Parent) в корневом стеке: у корня нет уровня выше"
private const val CLOSED_ENTRY_GONE = "Запись чужой Activity уже снята: её ответ не учтён"
private const val CLOSED_ENTRY_FIRST =
    "Запись чужой Activity — первая в стеке: снять её нельзя, её ответ не учтён"

// Адрес определяется от источника один раз: шаги Sequence идут к нему, даже если PopTo снял сам источник.
// Отказ шага — отказ всей Sequence, дерево не меняется.
internal class CommandReducer(
    private val pushReducer: PushReducer,
    private val popReducer: PopReducer,
    private val stackReducer: StackReducer,
    private val stackTrimmer: StackTrimmer,
) {

    fun reduceFrom(
        state: NavigationState,
        entryId: String,
        command: NavigationCommand,
    ): Reduction {
        val location = state.findLocation(entryId) ?: return Reduction.Rejected(warning = SOURCE_GONE)
        val target = StackTarget(state = state, address = location.address)
        return when (command) {
            is NavigationCommand.StackCommand -> if (location.isTopmost) {
                reduceAt(target, command)
            } else {
                Reduction.Rejected(warning = SOURCE_NOT_ON_TOP)
            }

            is NavigationCommand.OnSelf -> if (location.isStackTopmost) {
                val stackCommand = command.command
                val trimmedTarget = stackTrimmer.trimAbove(
                    target,
                    entryId,
                    stackCommand,
                )
                reduceAt(trimmedTarget, stackCommand)
            } else {
                Reduction.Rejected(warning = SOURCE_STACK_COVERED)
            }

            is NavigationCommand.OnTop -> reduceOnTop(
                state = state,
                entryId = entryId,
                location = location,
                command = command,
            )
        }
    }

    // Ответ чужой Activity закрывает только её запись: экраны, открытые над ней (ссылка из onNewIntent), остаются.
    // Запись уже снята (PopTo, «назад») — ответ опоздал. result = null — Activity закрыта, а результата у неё нет.
    fun closeEntry(
        state: NavigationState,
        entryId: String,
        result: NavigationResult?,
    ): Reduction {
        val location = state.findLocation(entryId) ?: return Reduction.Rejected(warning = CLOSED_ENTRY_GONE)
        val target = StackTarget(state = state, address = location.address)
        val index = target.entries
            .indexOfFirst { entry -> entry.id == entryId }
        if (index == 0) return Reduction.Rejected(warning = CLOSED_ENTRY_FIRST)
        return popReducer.dropEntry(
            target = target,
            index = index,
            result = result,
        )
    }

    // Команда держателя: новый экран, открытый ею, отдаёт результат хосту — Router Activity или окна.
    fun reduceFromHost(state: NavigationState, command: NavigationCommand.StackCommand): Reduction {
        return reduceStack(
            StackTarget(state = state, address = StackAddress.Root),
            command,
            isFromHost = true,
        )
    }

    fun reduceAt(target: StackTarget, command: NavigationCommand.StackCommand): Reduction {
        return reduceStack(
            target,
            command,
            isFromHost = false,
        )
    }

    // isFromHost — команда держателя: открытые ею новые экраны отдают результат хосту, а не записи под ними.
    private fun reduceStack(
        target: StackTarget,
        command: NavigationCommand.StackCommand,
        isFromHost: Boolean,
    ): Reduction {
        return when (command) {
            is NavigationCommand.Push -> push(
                target,
                command,
                isFromHost,
            )

            is NavigationCommand.Replace -> pushReducer.replace(target, command)

            is NavigationCommand.NewStack -> pushReducer.newStack(target, command)

            is NavigationCommand.Pop -> popReducer.pop(target, command.result)

            is NavigationCommand.PopTo -> popReducer.popTo(target, command)

            is NavigationCommand.SelectStack -> stackReducer.selectStack(target, command.stack)

            is NavigationCommand.Sequence -> reduceSequence(
                target,
                command,
                isFromHost,
            )

            is NavigationCommand.OnParent -> reduceStack(
                findParent(target),
                command.command,
                isFromHost,
            )

            is NavigationCommand.OnRoot -> reduceStack(
                target.copy(address = StackAddress.Root),
                command.command,
                isFromHost,
            )

            is NavigationCommand.OnChild -> reduceStack(
                findChild(target),
                command.command,
                isFromHost,
            )
        }
    }

    // Ссылку на хоста получает только новая запись: pushAbove без границы кладёт так же, как push. Запись, которую
    // PopTo или MoveToTop нашли в стеке, сохраняет своего открывшего — её результат ждёт экран, который её открыл.
    private fun push(
        target: StackTarget,
        command: NavigationCommand.Push,
        isFromHost: Boolean,
    ): Reduction {
        if (!isFromHost || hasReusableEntry(target, command)) return pushReducer.push(target, command)
        return pushReducer.pushAbove(
            target = target,
            command = command,
            boundaryIndex = PopReducer.NOT_FOUND,
            openerId = PopReducer.HOST_OPENER_ID,
        )
    }

    private fun hasReusableEntry(target: StackTarget, command: NavigationCommand.Push): Boolean {
        if (command.ifExists == IfExists.Add) return false
        return target.entries
            .any { entry -> entry.route == command.route }
    }

    private fun reduceSequence(
        target: StackTarget,
        sequence: NavigationCommand.Sequence,
        isFromHost: Boolean,
    ): Reduction {
        val initial: Reduction = Reduction.Applied(state = target.state)
        val commands = sequence.commands
        return commands.fold(initial) { reduction, step ->
            when (reduction) {
                is Reduction.Applied -> reduction.then(
                    reduceStack(
                        target.copy(state = reduction.state),
                        step,
                        isFromHost,
                    ),
                )

                is Reduction.Rejected -> reduction
            }
        }
    }

    // Источник уже открыл экран, и тот не закрыт — отказ: двойной тап, другая кнопка, запоздалая команда. Ссылку на
    // источник держит только запись над ним, поэтому хватает поиска по всему дереву.
    private fun reduceOnTop(
        state: NavigationState,
        entryId: String,
        location: EntryLocation,
        command: NavigationCommand.OnTop,
    ): Reduction {
        if (!location.isStackTopmost) return Reduction.Rejected(warning = ON_TOP_STACK_COVERED)
        val isAlreadyOpen = state.getAllEntries()
            .any { entry -> entry.openerId == entryId }
        if (isAlreadyOpen) return Reduction.Rejected(warning = ON_TOP_ALREADY_OPEN)
        val address = findOnTopAddress(
            state,
            location.address,
            command.stack,
        )
        val target = StackTarget(state = state, address = address)
        val boundaryIds = state.getContainerPath(entryId)
            .map { container -> container.id } + entryId
        val boundaryIndex = target.entries.indexOfLast { entry -> entry.id in boundaryIds }
        return pushReducer.pushAbove(
            target = target,
            command = command.push,
            boundaryIndex = boundaryIndex,
            openerId = entryId,
        )
    }

    private fun findOnTopAddress(
        state: NavigationState,
        address: StackAddress,
        stack: TargetStack,
    ): StackAddress {
        return when (stack) {
            TargetStack.Self -> address

            TargetStack.Parent -> requireParentAddress(
                state,
                address,
                ON_TOP_PARENT_AT_ROOT,
            )

            TargetStack.Root -> StackAddress.Root
        }
    }

    private fun findParent(target: StackTarget): StackTarget {
        val parent = requireParentAddress(
            target.state,
            target.address,
            ON_PARENT_AT_ROOT,
        )
        return target.copy(address = parent)
    }

    private fun requireParentAddress(
        state: NavigationState,
        address: StackAddress,
        atRootMessage: String,
    ): StackAddress {
        return checkNotNull(state.findParentAddress(address)) { atRootMessage }
    }

    private fun findChild(target: StackTarget): StackTarget {
        val top = target.entries.last()
        val container = checkNotNull(top.container) { ON_CHILD_NOT_CONTAINER }
        return target.copy(address = StackAddress.Container(containerId = top.id, startRoute = container.activeStack))
    }
}
