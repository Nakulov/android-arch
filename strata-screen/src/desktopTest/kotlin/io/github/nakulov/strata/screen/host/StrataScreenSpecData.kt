package io.github.nakulov.strata.screen.host

import androidx.compose.foundation.text.BasicText
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.ResultType
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
import io.github.nakulov.strata.screen.fixture.news.ScreenTestResult
import io.github.nakulov.strata.screen.fixture.view.ScreenTestRoute
import io.github.nakulov.strata.screen.fixture.view.TestScreen
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents

const val SCREEN_INITIAL_COUNT = 4
const val SCREEN_RESULT_COUNT = 3
const val SCREEN_UNHANDLED_RESULT = "TestRouter: результат не обработан — ScreenTestResult(count=3)"
const val SCREEN_NEXT_TITLE = "Следующий"
const val SCREEN_PICKER_TITLE = "Выбор"

fun makeTestScreen(events: ScreenTestEvents): TestScreen {
    return TestScreen(
        events = events,
        initialCount = SCREEN_INITIAL_COUNT,
        newsOnHidden = null,
    )
}

fun makeHiddenNewsScreen(events: ScreenTestEvents): TestScreen {
    return TestScreen(
        events = events,
        initialCount = SCREEN_INITIAL_COUNT,
        newsOnHidden = ScreenTestNews.Shown(count = SCREEN_INITIAL_COUNT),
    )
}

// Next — полноэкранный экран с результатом, Picker — диалог с результатом: один механизм забора для обоих.
fun makeScreenTestScreens(homeScreen: TestScreen): Screens {
    return Screens(
        setOf(
            screen<ScreenTestRoute.Home> { _ -> homeScreen.Content() },
            screen<ScreenTestRoute.Next>(result = ResultType.of<ScreenTestResult>()) { _ ->
                BasicText(text = SCREEN_NEXT_TITLE)
            },
            screen<ScreenTestRoute.Picker>(
                presentation = DialogPresentation(),
                result = ResultType.of<ScreenTestResult>(),
            ) { _ -> BasicText(text = SCREEN_PICKER_TITLE) },
        ),
    )
}
