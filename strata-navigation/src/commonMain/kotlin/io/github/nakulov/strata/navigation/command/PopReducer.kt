package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.tree.StackTarget

private const val POP_WITHOUT_TARGET = "Pop без цели: в стеке одна запись — решает Router по CommandResult.NotExecuted"
private const val POP_TO_WITHOUT_TARGET = "PopTo без цели: записи этого класса в стеке нет"
private const val POP_TO_EMPTY_STACK = "PopTo с isInclusive снял бы весь стек"
private const val RESULT_REPLACED = "Новый результат заменил незабранный: экран под ним не получил прошлый"
private const val RESULT_DROPPED = "PopTo с результатом: цель уже на вершине — снимать нечего, результат не доставлен"

// Команды, которые снимают записи; результат получает запись, ставшая верхней, — он переживает убийство процесса
// вместе с деревом.
internal class PopReducer(
    private val screens: Screens,
) {

    companion object {

        // Результат indexOf* для записи, которой нет в стеке; общий для редьюсеров стека.
        const val NOT_FOUND = -1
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

    private fun dropAbove(
        target: StackTarget,
        keptCount: Int,
        result: NavigationResult?,
    ): Reduction {
        val entries = target.entries
        if (keptCount == entries.size) {
            val warnings = if (result != null) listOf(RESULT_DROPPED) else emptyList()
            return Reduction.Applied(state = target.state, warnings = warnings)
        }
        val top = entries.last()
        result?.let { value -> screens.requireDeclaredResult(top.route, value) }
        val receiver = entries[keptCount - 1]
        val warnings = if (result != null && receiver.result != null) listOf(RESULT_REPLACED) else emptyList()
        val kept = entries.take(keptCount - 1) + receiver.copy(result = result ?: receiver.result)
        return Reduction.Applied(state = target.withEntries(kept), warnings = warnings)
    }
}
