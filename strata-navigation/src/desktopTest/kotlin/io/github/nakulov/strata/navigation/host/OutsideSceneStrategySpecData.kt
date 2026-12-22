package io.github.nakulov.strata.navigation.host

import androidx.compose.foundation.text.BasicText
import io.github.nakulov.strata.navigation.StrataNavigationTestApi
import io.github.nakulov.strata.navigation.TestResult
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.OutsidePresentation
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen

const val OUTSIDE_HOME_TEXT = "Главный"
const val OUTSIDE_TEXT = "Чужая Activity"

// Picker в спеке — запись чужой Activity: метка показа та же, что у activity<R, O>.
@OptIn(StrataNavigationTestApi::class)
fun makeOutsideHolder(start: TestRoute, logger: StrataNavigationLogger): NavigationHolder {
    return createDetachedNavigationHolder(
        Screens(
            setOf(
                screen<TestRoute.Home> { _ -> BasicText(text = OUTSIDE_HOME_TEXT) },
                screen<TestRoute.Picker, TestResult>(presentation = OutsidePresentation()) { _ ->
                    BasicText(text = OUTSIDE_TEXT)
                },
            ),
        ),
        start,
        logger,
    )
}
