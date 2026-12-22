package io.github.nakulov.strata.screen.host

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
import io.github.nakulov.strata.screen.fixture.news.ScreenTestResult
import io.github.nakulov.strata.screen.fixture.view.NoNavigationScreen
import io.github.nakulov.strata.screen.fixture.view.ScreenTestRoute
import io.github.nakulov.strata.screen.fixture.view.TestScreen
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents

const val SCREEN_INITIAL_COUNT = 4
const val SCREEN_RESULT_COUNT = 3
const val SCREEN_INITIAL_TEXT = "Счёт: 4"
const val SCREEN_SAVED_COUNT = 7
const val SCREEN_SAVED_TEXT = "Счёт: 7"
const val SCREEN_FIRST_SAVED_TEXT = "Первый кадр: 7"
const val SCREEN_FEATURE_KEY = "strata.feature.io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature#0"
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

fun makeTestHolder(homeScreen: TestScreen, navigationLogger: StrataNavigationLogger): NavigationHolder {
    return testNavigationHolder(
        makeScreens { homeScreen.Content() },
        ScreenTestRoute.Home,
        navigationLogger,
    )
}

fun makeNoNavigationHolder(
    homeScreen: NoNavigationScreen,
    navigationLogger: StrataNavigationLogger,
): NavigationHolder {
    return testNavigationHolder(
        makeScreens { homeScreen.Content() },
        ScreenTestRoute.Home,
        navigationLogger,
    )
}

fun makeTwoScreensHolder(
    firstScreen: NoNavigationScreen,
    secondScreen: TestScreen,
    navigationLogger: StrataNavigationLogger,
): NavigationHolder {
    return testNavigationHolder(
        makeScreens {
            firstScreen.Content()
            secondScreen.Content()
        },
        ScreenTestRoute.Home,
        navigationLogger,
    )
}

fun makeSavedTestScreen(events: ScreenTestEvents): TestScreen {
    return TestScreen(
        events = events,
        initialCount = SCREEN_SAVED_COUNT,
        newsOnHidden = null,
    )
}

// Экран — из State: после «убийства процесса» запись та же, а экран создаётся заново.
fun makeProcessTestHolder(homeScreen: State<TestScreen>, navigationLogger: StrataNavigationLogger): NavigationHolder {
    return testNavigationHolder(
        makeScreens {
            homeScreen.value
                .Content()
        },
        ScreenTestRoute.Home,
        navigationLogger,
    )
}

fun makeProbedTestHolder(
    homeScreen: TestScreen,
    keysConsumer: (Set<String>) -> Unit,
    navigationLogger: StrataNavigationLogger,
): NavigationHolder {
    return testNavigationHolder(
        makeScreens {
            homeScreen.Content()
            SavedStateProbe(keysConsumer)
        },
        ScreenTestRoute.Home,
        navigationLogger,
    )
}

// Next — полноэкранный экран с результатом, Picker — диалог с результатом: один механизм забора для обоих.
private fun makeScreens(homeContent: @Composable () -> Unit): Screens {
    return Screens(
        setOf(
            screen<ScreenTestRoute.Home> { _ -> homeContent() },
            screen<ScreenTestRoute.Next, ScreenTestResult> { _ -> BasicText(text = SCREEN_NEXT_TITLE) },
            screen<ScreenTestRoute.Picker, ScreenTestResult>(presentation = DialogPresentation()) { _ ->
                BasicText(text = SCREEN_PICKER_TITLE)
            },
        ),
    )
}
