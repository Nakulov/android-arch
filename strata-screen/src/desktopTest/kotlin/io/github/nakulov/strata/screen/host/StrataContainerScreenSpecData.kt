package io.github.nakulov.strata.screen.host

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.container
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.screen.fixture.news.ScreenTestResult
import io.github.nakulov.strata.screen.fixture.view.ScreenTestRoute
import io.github.nakulov.strata.screen.fixture.view.TestContainerScreen
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewModel
import io.github.nakulov.strata.screen.viewmodel.requireViewModel

const val CONTAINER_COUNT = 4
const val CONTAINER_RESULT_COUNT = 3
const val CONTAINER_HOME_SHOWN = "Вкладка: Home"
const val CONTAINER_SECOND_SHOWN = "Вкладка: SecondTab"
const val CONTAINER_SECOND_TITLE = "Экран: SecondTab"
const val CONTAINER_NEXT_TITLE = "Экран: Next"
const val CONTAINER_COUNT_SHOWN = "Счёт контейнера: 4"
const val CONTAINER_SAVED_COUNT_SHOWN = "Счёт контейнера: 7"

private const val CONTAINER_HOME_TITLE = "Экран: Home"
private const val CONTAINER_PICKER_TITLE = "Выбор"
private const val CONTAINER_COUNT_PREFIX = "Счёт контейнера: "
private const val CONTAINER_SAVED_COUNT = 7

fun makeContainerHolder(events: ScreenTestEvents, navigationLogger: StrataNavigationLogger): NavigationHolder {
    val containerScreen = makeTestContainerScreen(events)
    return testNavigationHolder(
        Screens(
            setOf(
                makeContainer { containerScreen },
                screen<ScreenTestRoute.Home> { _ -> BasicText(text = CONTAINER_HOME_TITLE) },
                screen<ScreenTestRoute.SecondTab> { _ -> BasicText(text = CONTAINER_SECOND_TITLE) },
                screen<ScreenTestRoute.Next, ScreenTestResult> { _ -> BasicText(text = CONTAINER_NEXT_TITLE) },
                makePicker(),
            ),
        ),
        ScreenTestRoute.Container,
        navigationLogger,
    )
}

fun makeTestContainerScreen(events: ScreenTestEvents): TestContainerScreen {
    return TestContainerScreen(events, initialCount = CONTAINER_COUNT)
}

fun makeSavedContainerScreen(events: ScreenTestEvents): TestContainerScreen {
    return TestContainerScreen(events, initialCount = CONTAINER_SAVED_COUNT)
}

// Вложенный экран берёт ViewModel контейнера: не создана раньше него — requireViewModel падает. Экран контейнера — из
// State: после «убийства процесса» запись та же, а экран создаётся заново.
fun makeSharedContainerHolder(
    containerScreen: State<TestContainerScreen>,
    navigationLogger: StrataNavigationLogger,
): NavigationHolder {
    return testNavigationHolder(
        Screens(
            setOf(
                makeContainer { containerScreen.value },
                screen<ScreenTestRoute.Home> { _, parent ->
                    val state = remember(parent) { parent.requireViewModel<TestViewModel>() }
                        .viewState
                        .value
                    BasicText(text = CONTAINER_COUNT_PREFIX + state.count)
                },
                screen<ScreenTestRoute.SecondTab> { _ -> BasicText(text = CONTAINER_SECOND_TITLE) },
            ),
        ),
        ScreenTestRoute.Container,
        navigationLogger,
    )
}

private fun makeContainer(
    containerScreenSupplier: () -> TestContainerScreen,
): ScreenFactory<ScreenTestRoute.Container> {
    return container<ScreenTestRoute.Container>(
        stacksFunction = { _ -> listOf<Route>(ScreenTestRoute.Home, ScreenTestRoute.SecondTab) },
    ) { _, scope -> containerScreenSupplier().Content(scope) }
}

private fun makePicker(): ScreenFactory<ScreenTestRoute.Picker> {
    return screen<ScreenTestRoute.Picker, ScreenTestResult>(presentation = DialogPresentation()) { _ ->
        BasicText(text = CONTAINER_PICKER_TITLE)
    }
}
