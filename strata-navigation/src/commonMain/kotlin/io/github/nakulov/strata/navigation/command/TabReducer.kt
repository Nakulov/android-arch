package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.tree.StackTarget

private const val NOT_CONTAINER =
    "SelectTab: на вершине стека не контейнер — вкладку выбирает контейнер или OnParent(SelectTab) из вкладки"

// Повтор активной вкладки снимает её стек до корня — как повторный тап по вкладке в нижней панели.
internal class TabReducer {

    fun selectTab(target: StackTarget, tab: Route): Reduction {
        val entries = target.entries
        val top = entries.last()
        val container = checkNotNull(top.container) { NOT_CONTAINER }
        val tabEntries = container.requireStack(tab)
            .entries
        val selected = if (container.activeStack == tab) {
            container.withStackEntries(tab, tabEntries.take(n = 1))
        } else {
            container.copy(activeStack = tab)
        }
        val current = target.state
        return Reduction.Applied(state = current.withEntry(top.id) { entry -> entry.copy(container = selected) })
    }
}
