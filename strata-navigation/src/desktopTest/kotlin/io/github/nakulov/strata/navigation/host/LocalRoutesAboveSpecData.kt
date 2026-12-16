package io.github.nakulov.strata.navigation.host

import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.container
import io.github.nakulov.strata.navigation.screen.screen

const val ABOVE_FIRST_KEY = 1L
const val ABOVE_SECOND_KEY = 2L
const val ABOVE_NOTHING = "Над списком: []"
const val ABOVE_FIRST_ITEM = "Над списком: [Item(id=1)]"
const val ABOVE_SECOND_ITEM = "Над списком: [Item(id=2)]"
const val ABOVE_ITEM_AND_DIALOG = "Над списком: [Item(id=1), Picker]"
const val ABOVE_FIRST_ITEM_SCREEN = "Элемент 1"
const val ABOVE_PICKER_SCREEN = "Выбор"

// Список подписывает себя маршрутами над собой; касание меняет открытую деталь на вторую.
fun makeAboveScreens(): Screens {
    return Screens(
        setOf(
            container<TestRoute.Tabs>(tabsFunction = { _ -> listOf(TestRoute.Feed) }) { _, scope -> scope.Content() },
            screen<TestRoute.Feed> { _ ->
                val navigator = LocalNavigator.current
                BasicText(
                    text = "Над списком: ${LocalRoutesAbove.current}",
                    modifier = Modifier.clickable { navigator.execute(makeAboveOpenSecondItem()) },
                )
            },
            screen<TestRoute.Item> { route -> BasicText(text = "Элемент ${route.id}") },
            screen<TestRoute.Picker>(presentation = DialogPresentation()) { _ ->
                BasicText(text = ABOVE_PICKER_SCREEN)
            },
        ),
    )
}

fun makeAbovePushFirstItem(): NavigationCommand.StackCommand {
    return NavigationCommand.OnChild(command = makeAbovePushItem(ABOVE_FIRST_KEY))
}

fun makeAbovePushItemAndDialog(): NavigationCommand.StackCommand {
    return NavigationCommand.Sequence(
        commands = listOf(
            makeAbovePushFirstItem(),
            NavigationCommand.OnChild(command = NavigationCommand.Push(route = TestRoute.Picker)),
        ),
    )
}

// Диалог — в корневом стеке, над вкладками.
fun makeAbovePushRootDialog(): NavigationCommand.StackCommand {
    return NavigationCommand.Push(route = TestRoute.Picker)
}

private fun makeAboveOpenSecondItem(): NavigationCommand {
    return NavigationCommand.OnSelf(command = makeAbovePushItem(ABOVE_SECOND_KEY))
}

private fun makeAbovePushItem(itemId: Long): NavigationCommand.StackCommand {
    return NavigationCommand.Push(route = TestRoute.Item(id = itemId))
}
