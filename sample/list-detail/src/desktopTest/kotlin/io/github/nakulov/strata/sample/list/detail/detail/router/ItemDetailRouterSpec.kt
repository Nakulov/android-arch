package io.github.nakulov.strata.sample.list.detail.detail.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class ItemDetailRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val navigator = RecordingNavigator()
    val router = ItemDetailRouter(navigator, logger)

    given(name = "открыты настройки") {
        `when` {
            router.onNavigation(ItemDetailNavigation.OpenSettings)
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = ItemSettingsRoute))
            }
        }
    }
})
