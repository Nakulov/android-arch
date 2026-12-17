package io.github.nakulov.strata.navigation.host

import androidx.compose.foundation.text.BasicText
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen

const val TRANSFORM_LIST = "Список"
const val TRANSFORM_ITEM = "Элемент"

// Начало перехода: растворение длится 300 мс, уходящий экран ещё на месте.
const val TRANSFORM_START_MILLIS = 64L

fun makeTransformScreens(): Screens {
    return Screens(
        setOf(
            screen<TestRoute.Feed> { _ -> BasicText(text = TRANSFORM_LIST) },
            screen<TestRoute.Item> { _ -> BasicText(text = TRANSFORM_ITEM) },
        ),
    )
}

fun makeTransformOpenItem(): NavigationCommand.StackCommand {
    return NavigationCommand.Push(route = TestRoute.Item(id = 1))
}
