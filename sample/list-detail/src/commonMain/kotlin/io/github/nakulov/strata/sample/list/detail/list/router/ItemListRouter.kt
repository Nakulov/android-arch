package io.github.nakulov.strata.sample.list.detail.list.router

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.command.IfExists
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.list.detail.api.model.FilterResult
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRoute
import io.github.nakulov.strata.sample.list.detail.filter.router.ItemFilterRoute
import io.github.nakulov.strata.sample.list.detail.list.view.ItemListActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Список меняет элемент через OnSelf, а фильтр открывает через OnTop: над списком на вершине стека открыт элемент, и
// он должен остаться. PopTo — тап по открытому элементу оставляет его как есть.
internal class ItemListRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<ItemListNavigation, ItemListActions>(
    navigationClass = ItemListNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: ItemListNavigation) {
        when (news) {
            is ItemListNavigation.OpenItem -> openItem(news.id)
            is ItemListNavigation.OpenFilter -> openFilter()
        }
    }

    override fun onResult(result: NavigationResult, actions: ItemListActions) {
        when (result) {
            is FilterResult -> actions.applyFilter(result.filter)
            else -> super.onResult(result, actions)
        }
    }

    private fun openItem(id: Int) {
        val push = NavigationCommand.Push(route = ItemDetailRoute(id = id), ifExists = IfExists.PopTo)
        navigator.execute(NavigationCommand.OnSelf(command = push))
    }

    private fun openFilter() {
        navigator.execute(NavigationCommand.OnTop(push = NavigationCommand.Push(route = ItemFilterRoute)))
    }
}
