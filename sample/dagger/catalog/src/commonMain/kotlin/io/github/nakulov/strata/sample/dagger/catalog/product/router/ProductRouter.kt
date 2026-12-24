package io.github.nakulov.strata.sample.dagger.catalog.product.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.catalog.product.view.ProductActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import javax.inject.Inject

internal class ProductRouter
@Inject constructor(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<ProductNavigation, ProductActions>(navigationClass = ProductNavigation::class, logger) {

    override fun onNavigation(news: ProductNavigation) {
        when (news) {
            is ProductNavigation.Closed -> navigator.execute(NavigationCommand.Pop())
        }
    }
}
