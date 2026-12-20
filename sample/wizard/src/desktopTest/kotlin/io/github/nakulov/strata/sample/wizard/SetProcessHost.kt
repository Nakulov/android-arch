package io.github.nakulov.strata.sample.wizard

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.test.process.TestProcess

// Хост внутри TestProcess: process.restart() пересоздаёт держатель, как после убийства процесса.
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.setProcessHost(
    process: TestProcess,
    screens: Screens,
    logger: StrataNavigationLogger,
) {
    setContent {
        process.Content {
            StrataNavHost(
                rememberNavigationHolder(
                    screens,
                    HostTestRoute,
                    logger,
                ),
            )
        }
    }
}
