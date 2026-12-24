package io.github.nakulov.strata.sample.dagger.launch.main.view

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.sample.dagger.launch.main.feature.launch.LaunchFeature
import io.github.nakulov.strata.sample.dagger.launch.main.viewmodel.LaunchViewModel
import io.kotest.core.spec.style.BehaviorSpec

@OptIn(ExperimentalTestApi::class)
class LaunchViewSpec : BehaviorSpec({
    given(name = "Activity показана") {
        val viewModel = LaunchViewModel(LaunchFeature())
        val state = viewModel.viewState
            .value
        val view = LaunchView(makeStackSlot())
        `when` {
            runComposeUiTest {
                setContent { view.Content(state, viewModel.actions) }
                then {
                    onNodeWithText(STACK_TEXT).assertExists()
                }
            }
        }
    }
})
