package io.github.nakulov.strata.sample.palette.main.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.test.FakeContractRoute
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.palette.main.view.PaletteActions
import io.github.nakulov.strata.sample.picker.api.PickerContract
import io.github.nakulov.strata.sample.picker.api.model.PickerResult
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.confirmVerified
import io.mockk.mockk
import io.mockk.verifySequence

class PaletteRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
    val actions = mockk<PaletteActions>(relaxUnitFun = true)
    val navigator = RecordingNavigator()
    val router = PaletteRouter(
        navigator,
        logger,
        PickerContract { input -> FakeContractRoute(input = input) },
    )

    given(name = "открыт выбор с текущим цветом") {
        `when` {
            router.onNavigation(PaletteNavigation.OpenPicker(selected = PALETTE_RED))
            then {
                navigator.commands shouldBe listOf(makeOpenPickerCommand())
            }
        }
    }

    given(name = "выбран цвет") {
        `when` {
            router.onResult(PickerResult.Picked(color = PALETTE_GREEN), actions)
            then {
                verifySequence { actions.select(PALETTE_GREEN) }
            }
        }
    }

    given(name = "цвет сброшен") {
        `when` {
            router.onResult(PickerResult.Cleared, actions)
            then {
                verifySequence { actions.clear() }
            }
        }
    }

    given(name = "результат чужого экрана") {
        `when` {
            router.onResult(PaletteForeignResult, actions)
            then {
                verifySequence { logger.warn(message = PALETTE_UNHANDLED_MESSAGE) }
                confirmVerified(actions)
            }
        }
    }
})
