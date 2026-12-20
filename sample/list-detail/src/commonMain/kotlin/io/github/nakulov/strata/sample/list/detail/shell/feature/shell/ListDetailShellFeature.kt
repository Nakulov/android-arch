package io.github.nakulov.strata.sample.list.detail.shell.feature.shell

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.ListDetailShellAction
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.ListDetailShellState
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.TabItem
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailShellNavigation

// Фича оболочки: выбор вкладки — News в Router. Активной вкладки в состоянии нет: ей владеет дерево навигации.
internal class ListDetailShellFeature(
    tabs: List<TabItem>,
) : Feature<ListDetailShellAction, ListDetailShellState, ListDetailShellAction, ListDetailShellNavigation>(
    initialState = ListDetailShellState(tabs = tabs),
    actor = ListDetailShellActor(),
    reducer = { state, _ -> state },
    postProcessor = { _, effect ->
        when (effect) {
            is ListDetailShellAction.Select -> listOf(
                Reaction.Out(news = ListDetailShellNavigation.SelectTab(tab = effect.tab)),
            )
        }
    },
)
