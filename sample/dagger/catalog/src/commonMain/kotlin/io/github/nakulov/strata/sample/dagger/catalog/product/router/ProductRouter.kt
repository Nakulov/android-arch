package io.github.nakulov.strata.sample.dagger.catalog.product.router

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.command.TargetStack
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.catalog.product.view.ProductActions
import io.github.nakulov.strata.sample.dagger.checkout.api.CheckoutContract
import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutInput
import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutResult
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import javax.inject.Inject

// Оформление занимает всё окно, поэтому открывается в корневом стеке. OnTop — чтобы результат пришёл карточке: Push из
// корневого стека отдал бы его контейнеру разделов.
internal class ProductRouter
@Inject constructor(
    private val navigator: Navigator,
    private val checkout: CheckoutContract,
    logger: StrataScreenLogger,
) : Router<ProductNavigation, ProductActions>(navigationClass = ProductNavigation::class, logger) {

    override fun onNavigation(news: ProductNavigation) {
        when (news) {
            is ProductNavigation.OpenCheckout -> openCheckout(news)
            is ProductNavigation.Closed -> navigator.execute(NavigationCommand.Pop())
        }
    }

    override fun onResult(result: NavigationResult, actions: ProductActions) {
        if (result is CheckoutResult) {
            actions.showOrdered()
        } else {
            super.onResult(result, actions)
        }
    }

    private fun openCheckout(news: ProductNavigation.OpenCheckout) {
        val input = CheckoutInput(productId = news.productId, quantity = news.quantity)
        val push = NavigationCommand.Push(route = checkout.createRoute(input))
        navigator.execute(NavigationCommand.OnTop(push = push, stack = TargetStack.Root))
    }
}
