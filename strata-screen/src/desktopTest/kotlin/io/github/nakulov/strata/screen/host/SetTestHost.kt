package io.github.nakulov.strata.screen.host

import androidx.compose.runtime.State
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.screen.log.StrataScreenLogger

// isShown читается внутри композиции: смена значения перерисовывает хост.
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.setTestHost(
    holder: NavigationHolder,
    logger: StrataScreenLogger,
    isShown: State<Boolean>,
) {
    setContent {
        TestHost(
            holder = holder,
            logger = logger,
            isShown = isShown.value,
        )
    }
}
