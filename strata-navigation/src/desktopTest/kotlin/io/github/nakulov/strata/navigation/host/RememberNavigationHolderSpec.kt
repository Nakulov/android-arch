package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import io.mockk.verifySequence

@OptIn(ExperimentalTestApi::class)
class RememberNavigationHolderSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val events = mockk<HostEvents>(relaxUnitFun = true)
    val logger = mockk<StrataNavigationLogger>(relaxUnitFun = true)

    given(name = "держатель владельца композиции") {
        `when` {
            runComposeUiTest {
                setContent {
                    val holder = rememberNavigationHolder(
                        makeRememberScreens(),
                        TestRoute.Home,
                        logger,
                    )
                    LaunchedEffect(holder) { events.onBack(holder.back()) }
                }
                waitForIdle()
            }
            then {
                verifySequence { events.onBack(CommandResult.NotExecuted) }
            }
        }
    }
})
