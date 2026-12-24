package io.github.nakulov.strata.sample.dagger.catalog.product.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class ProductRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val navigator = RecordingNavigator()
    val router = ProductRouter(navigator, mockk<StrataScreenLogger>())

    given(name = "карточка закрыта") {
        `when` {
            router.onNavigation(ProductNavigation.Closed)
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Pop())
            }
        }
    }
})
