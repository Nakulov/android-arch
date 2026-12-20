package io.github.nakulov.strata.sample.list.detail.detail.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.list.detail.detail.view.ItemDetailActions
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router элемента: настройки ложатся поверх элемента в тот же стек.
internal class ItemDetailRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<ItemDetailNavigation, ItemDetailActions>(
    navigationClass = ItemDetailNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: ItemDetailNavigation) {
        when (news) {
            is ItemDetailNavigation.OpenSettings -> navigator.execute(NavigationCommand.Push(route = ItemSettingsRoute))
        }
    }
}
