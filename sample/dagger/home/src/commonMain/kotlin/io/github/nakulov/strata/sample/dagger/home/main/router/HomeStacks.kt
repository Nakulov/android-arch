package io.github.nakulov.strata.sample.dagger.home.main.router

import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.contract.createRoute
import io.github.nakulov.strata.sample.dagger.catalog.api.CatalogContract
import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
import javax.inject.Inject

private const val CATALOG = "Каталог"
private const val ORDERS = "Заказы"

// Один список разделов на стеки контейнера и на подписи панели: разойтись они не могут.
internal class HomeStacks
@Inject constructor(
    catalog: CatalogContract,
    orders: OrdersContract,
) : ContainerStacks<HomeRoute> {

    val sections: List<HomeSection> = listOf(
        HomeSection(title = CATALOG, route = catalog.createRoute()),
        HomeSection(title = ORDERS, route = orders.createRoute()),
    )

    override fun createStartRoutes(route: HomeRoute): List<Route> {
        return sections.map { section -> section.route }
    }
}
