package io.github.nakulov.strata.sample.picker.main.router

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.picker.api.model.PickerResult
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

private const val GREEN_COLOR = "зелёный"

class PickerRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val navigator = RecordingNavigator()
    val router = PickerRouter(navigator, logger)

    withGivens(
        nameFn = { case -> "новость: ${case.arg1}" },
        case(arg1 = PickerNavigation.Picked(color = GREEN_COLOR), arg2 = PickerResult.Picked(color = GREEN_COLOR)),
        case(arg1 = PickerNavigation.Cleared, arg2 = PickerResult.Cleared),
    ) { news, result ->
        `when` {
            router.onNavigation(news)
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Pop(result = result))
            }
        }
    }
})
