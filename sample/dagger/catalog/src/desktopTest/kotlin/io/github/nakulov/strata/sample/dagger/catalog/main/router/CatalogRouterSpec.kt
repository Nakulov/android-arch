package io.github.nakulov.strata.sample.dagger.catalog.main.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class CatalogRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val navigator = RecordingNavigator()
    val router = CatalogRouter(navigator, mockk<StrataScreenLogger>())

    given(name = "открыта карточка товара") {
        `when` {
            router.onNavigation(CatalogNavigation.OpenProduct(id = 2))
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = ProductRoute(id = 2)))
            }
        }
    }
})
