package io.github.nakulov.strata.sample.list.detail.settings.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.list.detail.settings.view.ItemSettingsActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router настроек: снимает свою запись без результата, под ней остаётся элемент.
internal class ItemSettingsRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<ItemSettingsNavigation, ItemSettingsActions>(
    navigationClass = ItemSettingsNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: ItemSettingsNavigation) {
        when (news) {
            is ItemSettingsNavigation.Closed -> navigator.execute(NavigationCommand.Pop())
        }
    }
}
