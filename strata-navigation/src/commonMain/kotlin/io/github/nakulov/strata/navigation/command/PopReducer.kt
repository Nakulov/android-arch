package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackTarget

private const val POP_WITHOUT_TARGET = "Pop без цели: в стеке одна запись — решает Router по CommandResult.NotExecuted"
private const val POP_TO_WITHOUT_TARGET = "PopTo без цели: записи этого класса в стеке нет"
private const val POP_TO_EMPTY_STACK = "PopTo с isInclusive снял бы весь стек"
private const val RESULT_REPLACED = "Новый результат заменил незабранный: экран под ним не получил прошлый"
private const val RESULT_DROPPED = "PopTo с результатом: цель уже на вершине — снимать нечего, результат не доставлен"
private const val RESULT_OPENER_GONE =
    "Результат экрана, открытого OnTop: открывшего нет в дереве — результат не доставлен"
private const val HOST_RESULT_REPLACED =
    "Новый результат заменил незабранный: Router Activity или окна не получил прошлый"

// Команды, которые снимают записи; результат получает открывший (OnTop), хост (экран открыт Push держателя) или
// запись, ставшая верхней, — он переживает убийство процесса вместе с деревом.
internal class PopReducer(
    private val screens: Screens,
) {

    companion object {

        // Результат indexOf* для записи, которой нет в стеке; общий для редьюсеров стека.
        const val NOT_FOUND = -1

        // openerId записи, открытой командой держателя: результат получит хост — Router Activity или окна. id
        // записей — UUID, с этим значением они не совпадают.
        const val HOST_OPENER_ID = "strata.host"
    }

    fun pop(target: StackTarget, result: NavigationResult?): Reduction {
        val entries = target.entries
        if (entries.size == 1) {
            return Reduction.Rejected(warning = POP_WITHOUT_TARGET)
        }
        val keptCount = entries.size - 1
        return dropAbove(
            target,
            keptCount,
            result,
        )
    }

    fun popTo(target: StackTarget, command: NavigationCommand.PopTo): Reduction {
        val entries = target.entries
        val routeClass = command.routeClass
        val index = entries.indexOfLast { entry -> routeClass.isInstance(entry.route) }
        val keptCount = if (command.isInclusive) index else index + 1
        return when {
            index == NOT_FOUND -> Reduction.Rejected(warning = POP_TO_WITHOUT_TARGET)

            keptCount == 0 -> Reduction.Rejected(warning = POP_TO_EMPTY_STACK)

            else -> dropAbove(
                target,
                keptCount,
                command.result,
            )
        }
    }

    // Снимает одну запись, где бы она ни была в стеке: экраны над ней остаются. Получатель — как у Pop: открывший,
    // хост или запись под ней. result = null — запись закрыта без результата, получать нечего. Индекс 0 сюда не
    // приходит: его отклоняет CommandReducer.closeEntry.
    fun dropEntry(
        target: StackTarget,
        index: Int,
        result: NavigationResult?,
    ): Reduction {
        val entries = target.entries
        val state = target.withEntries(entries.filterIndexed { position, _ -> position != index })
        if (result == null) return Reduction.Applied(state = state)
        val entry = entries[index]
        screens.requireDeclaredResult(entry.route, result)
        val receiverId = entry.openerId ?: entries[index - 1].id
        return deliverTo(
            state,
            receiverId,
            result,
        )
    }

    // Получатель — по нижней снятой записи: открытая OnTop отдаёт результат открывшему, в каком бы стеке он ни лежал,
    // остальные — записи под снятыми.
    private fun dropAbove(
        target: StackTarget,
        keptCount: Int,
        result: NavigationResult?,
    ): Reduction {
        if (result == null) return Reduction.Applied(state = target.withEntries(target.entries.take(keptCount)))
        if (keptCount == target.entries.size) {
            return Reduction.Applied(state = target.state, warnings = listOf(RESULT_DROPPED))
        }
        val entries = target.entries
        screens.requireDeclaredResult(entries.last().route, result)
        val receiverId = entries[keptCount].openerId ?: entries[keptCount - 1].id
        return deliverTo(
            target.withEntries(entries.take(keptCount)),
            receiverId,
            result,
        )
    }

    private fun deliverTo(
        state: NavigationState,
        receiverId: String,
        result: NavigationResult,
    ): Reduction {
        return if (receiverId == HOST_OPENER_ID) {
            deliverHostResult(state, result)
        } else {
            deliverResult(
                state,
                receiverId,
                result,
            )
        }
    }

    private fun deliverHostResult(state: NavigationState, result: NavigationResult): Reduction {
        val warnings = if (state.hostResult != null) listOf(HOST_RESULT_REPLACED) else emptyList()
        return Reduction.Applied(state = state.copy(hostResult = result), warnings = warnings)
    }

    private fun deliverResult(
        state: NavigationState,
        receiverId: String,
        result: NavigationResult,
    ): Reduction {
        val receiver = state.findEntry(receiverId) ?: return Reduction.Applied(
            state = state,
            warnings = listOf(RESULT_OPENER_GONE),
        )
        val warnings = if (receiver.result != null) listOf(RESULT_REPLACED) else emptyList()
        val delivered = state.withEntry(receiverId) { entry -> entry.copy(result = result) }
        return Reduction.Applied(state = delivered, warnings = warnings)
    }
}
