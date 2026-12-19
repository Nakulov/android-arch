package io.github.nakulov.strata.navigation.test.process

import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.LocalNavigator
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.navigation.test.SampleRoute

const val INCREMENT_TEXT = "Плюс один"
const val SAVEABLE_ONE_TEXT = "rememberSaveable: 1"
const val SAVEABLE_TWO_TEXT = "rememberSaveable: 2"
const val REMEMBERED_ZERO_TEXT = "remember: 0"
const val REMEMBERED_ONE_TEXT = "remember: 1"
const val VIEW_MODEL_ZERO_TEXT = "ViewModel: 0"
const val VIEW_MODEL_ONE_TEXT = "ViewModel: 1"
const val OPEN_SECOND_TEXT = "Открыть второй"
const val SECOND_TEXT = "Второй экран"
const val RESTART_IN_PROGRESS_TEXT = "TestProcess ещё перезапускается: дождись кадра через waitForIdle()"

fun makeStackScreens(): Screens {
    return Screens(
        setOf(
            screen<SampleRoute.First> { _ ->
                val navigator = LocalNavigator.current
                BasicText(
                    text = OPEN_SECOND_TEXT,
                    modifier = Modifier.clickable {
                        navigator.execute(NavigationCommand.Push(route = SampleRoute.Second))
                    },
                )
            },
            screen<SampleRoute.Second> { _ -> BasicText(text = SECOND_TEXT) },
        ),
    )
}
