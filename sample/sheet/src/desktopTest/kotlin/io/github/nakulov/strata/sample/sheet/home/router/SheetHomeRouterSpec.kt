package io.github.nakulov.strata.sample.sheet.home.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.sheet.api.model.SheetResult
import io.github.nakulov.strata.sample.sheet.counter.router.SheetRoute
import io.github.nakulov.strata.sample.sheet.home.view.SheetHomeActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.confirmVerified
import io.mockk.mockk
import io.mockk.verifySequence

class SheetHomeRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
    val actions = mockk<SheetHomeActions>(relaxUnitFun = true)
    val navigator = RecordingNavigator()
    val router = SheetHomeRouter(navigator, logger)

    given(name = "открыт sheet") {
        `when` {
            router.onNavigation(SheetHomeNavigation.OpenSheet)
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = SheetRoute))
            }
        }
    }

    given(name = "sheet завершён") {
        `when` {
            router.onResult(SheetResult(count = 2), actions)
            then {
                verifySequence { actions.showResult(count = 2) }
                confirmVerified(logger)
            }
        }
    }

    // Текст предупреждения — поведение базового Router, его проверяет спека strata-screen.
    given(name = "результат чужого экрана") {
        `when` {
            router.onResult(mockk<NavigationResult>(), actions)
            then {
                verifySequence { logger.warn(any()) }
                confirmVerified(actions)
            }
        }
    }
})
