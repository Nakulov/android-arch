package io.github.nakulov.strata.sample.tabs.shell.feature.tabs

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabItem
import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabsAction
import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabsState
import io.github.nakulov.strata.sample.tabs.shell.router.TabsNavigation

// Фича оболочки: выбор вкладки — News в Router. Активной вкладки в состоянии нет: ей владеет дерево навигации.
internal class TabsFeature(
    tabs: List<TabItem>,
) : Feature<TabsAction, TabsState, TabsAction, TabsNavigation>(
    initialState = TabsState(tabs = tabs),
    actor = TabsActor(),
    reducer = { state, _ -> state },
    postProcessor = { _, effect ->
        when (effect) {
            is TabsAction.Select -> listOf(Reaction.Out(news = TabsNavigation.SelectTab(tab = effect.tab)))
        }
    },
)
