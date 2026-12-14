package io.github.nakulov.strata.navigation.holder

import androidx.lifecycle.SavedStateHandle
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.kotest.assertions.json.shouldEqualJson
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

class NavigationHolderViewModelSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // viewModelScope работает на Dispatchers.Main — в тесте главного потока нет.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val handle = SavedStateHandle(mapOf(VIEW_MODEL_STATE_KEY to VIEW_MODEL_TWO_ENTRIES))
    val viewModel = NavigationHolderViewModel(
        handle = handle,
        screens = makeViewModelScreens(),
        start = TestRoute.Home,
        logger = mockk<StrataNavigationLogger>(relaxUnitFun = true),
    )

    shouldReturnTest(expected = makeViewModelTwoEntriesState()) {
        viewModel.holder
            .state
            .value
    }
    given(name = "команда после восстановления") {
        `when` {
            viewModel.holder
                .execute(NavigationCommand.Pop())
            then {
                handle.get<String>(VIEW_MODEL_STATE_KEY)
                    .shouldNotBeNull() shouldEqualJson VIEW_MODEL_ONE_ENTRY
            }
        }
    }
})
