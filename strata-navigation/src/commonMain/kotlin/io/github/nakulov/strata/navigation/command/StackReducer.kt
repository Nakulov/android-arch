package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.tree.StackTarget

private const val NOT_CONTAINER =
    "SelectStack: на вершине стека не контейнер — стек выбирает контейнер или OnParent(SelectStack) из его экрана"

// Повторный выбор активного стека закрывает в нём всё до первого экрана.
internal class StackReducer {

    fun selectStack(target: StackTarget, stack: Route): Reduction {
        val entries = target.entries
        val top = entries.last()
        val container = checkNotNull(top.container) { NOT_CONTAINER }
        val stackEntries = container.requireStack(stack)
            .entries
        val selected = if (container.activeStack == stack) {
            container.withStackEntries(stack, stackEntries.take(n = 1))
        } else {
            container.copy(activeStack = stack)
        }
        val current = target.state
        return Reduction.Applied(state = current.withEntry(top.id) { entry -> entry.copy(container = selected) })
    }
}
