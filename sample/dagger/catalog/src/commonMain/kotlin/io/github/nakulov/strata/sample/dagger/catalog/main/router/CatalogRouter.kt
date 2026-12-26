package io.github.nakulov.strata.sample.dagger.catalog.main.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.catalog.main.view.CatalogActions
import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import javax.inject.Inject

// Карточка — экран этого модуля, поэтому её маршрут виден без контракта.
internal class CatalogRouter
@Inject constructor(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<CatalogNavigation, CatalogActions>(navigationClass = CatalogNavigation::class, logger) {

    override fun onNavigation(news: CatalogNavigation) {
        when (news) {
            is CatalogNavigation.OpenProduct ->
                navigator.execute(NavigationCommand.Push(route = ProductRoute(id = news.id)))
        }
    }
}
