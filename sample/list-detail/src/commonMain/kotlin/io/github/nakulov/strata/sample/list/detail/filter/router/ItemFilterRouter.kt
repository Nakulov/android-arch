package io.github.nakulov.strata.sample.list.detail.filter.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.list.detail.api.model.FilterResult
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.sample.list.detail.filter.view.ItemFilterActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router фильтра: результат получает список, открывший фильтр, а не элемент под sheet.
internal class ItemFilterRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<ItemFilterNavigation, ItemFilterActions>(
    navigationClass = ItemFilterNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: ItemFilterNavigation) {
        when (news) {
            is ItemFilterNavigation.Selected -> finish(news.filter)
        }
    }

    private fun finish(filter: ItemFilter) {
        navigator.execute(NavigationCommand.Pop(result = FilterResult(filter = filter)))
    }
}
