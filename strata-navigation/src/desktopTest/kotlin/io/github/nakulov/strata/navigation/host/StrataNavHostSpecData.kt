package io.github.nakulov.strata.navigation.host

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import io.github.nakulov.strata.navigation.TestResult
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.ResultType
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen

const val HOST_HOME_LABEL = "Главный"
const val HOST_ITEM_LABEL = "Элемент"
const val HOST_PICKER_LABEL = "Выбор"
const val HOST_ITEM_KEY = 7L
const val HOST_FIRST_SHOW = 1
const val HOST_SECOND_SHOW = 2
const val HOST_ONE_ENTRY = 1
const val HOST_FORWARD = "forward"
const val HOST_BACKWARD = "backward"

fun makeHostPickedResult(): TestResult {
    return TestResult.Picked(id = HOST_ITEM_KEY)
}

fun makeOpenPickerCommand(): NavigationCommand {
    return NavigationCommand.Push(route = TestRoute.Picker)
}

fun makeOpenItemCommand(): NavigationCommand {
    return NavigationCommand.Push(route = TestRoute.Item(id = HOST_ITEM_KEY))
}

fun makeOneEntryRequests(): Set<Int> {
    return setOf(HOST_ONE_ENTRY)
}

fun makeCalledTransitions(): Set<String> {
    return setOf(HOST_FORWARD, HOST_BACKWARD)
}

// Переходы запоминают, какие из них спросил Nav3: множество, а не счётчик — число вызовов зависит от перекомпозиций.
fun makeHostTransitions(calledTransitions: MutableSet<String>): StrataTransitions {
    return StrataTransitions(
        forwardFunction = {
            calledTransitions += HOST_FORWARD
            makeHostFade()
        },
        backwardFunction = {
            calledTransitions += HOST_BACKWARD
            makeHostFade()
        },
        predictiveBackFunction = { _ -> makeHostFade() },
    )
}

// homeCommand — что открывает главный экран: диалог выбора или полноэкранный элемент.
fun makeHostScreens(events: HostEvents, homeCommand: NavigationCommand): Screens {
    return makeScreens(events, homeCommand, NavigationCommand.Pop())
}

// Главный экран открывает элемент, элемент открывает такой же элемент: два равных маршрута подряд.
fun makeRepeatedItemScreens(events: HostEvents): Screens {
    return makeScreens(events, makeOpenItemCommand(), makeOpenItemCommand())
}

fun makeHostLifecycleScreens(events: HostEvents): Screens {
    return Screens(setOf(screen<TestRoute.Home> { _ -> HostLifecycleScreen(events) }))
}

private fun makeHostFade(): ContentTransform {
    return fadeIn() togetherWith fadeOut()
}

private fun makeScreens(
    events: HostEvents,
    homeCommand: NavigationCommand,
    itemCommand: NavigationCommand,
): Screens {
    return Screens(
        setOf(
            screen<TestRoute.Home> { _ ->
                RouteTestScreen(
                    HOST_HOME_LABEL,
                    homeCommand,
                    events,
                )
            },
            screen<TestRoute.Item> { _ ->
                RouteTestScreen(
                    HOST_ITEM_LABEL,
                    itemCommand,
                    events,
                )
            },
            screen<TestRoute.Picker>(presentation = DialogPresentation(), result = ResultType.of<TestResult>()) { _ ->
                RouteTestScreen(
                    HOST_PICKER_LABEL,
                    NavigationCommand.Pop(result = makeHostPickedResult()),
                    events,
                )
            },
        ),
    )
}
