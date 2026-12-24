package io.github.nakulov.strata.sample.dagger.catalog.main.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.contract.createRoute
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.catalog.main.view.CatalogActions
import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductRoute
import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import javax.inject.Inject

// Карточка — экран этого модуля, её маршрут виден; заказы — другой модуль, их маршрут даёт контракт.
internal class CatalogRouter
@Inject constructor(
    private val navigator: Navigator,
    private val orders: OrdersContract,
    logger: StrataScreenLogger,
) : Router<CatalogNavigation, CatalogActions>(navigationClass = CatalogNavigation::class, logger) {

    override fun onNavigation(news: CatalogNavigation) {
        when (news) {
            is CatalogNavigation.OpenProduct ->
                navigator.execute(NavigationCommand.Push(route = ProductRoute(id = news.id)))

            is CatalogNavigation.OpenOrders -> navigator.execute(NavigationCommand.Push(route = orders.createRoute()))
        }
    }
}
