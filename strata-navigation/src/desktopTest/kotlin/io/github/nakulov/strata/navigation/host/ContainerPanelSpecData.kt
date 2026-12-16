package io.github.nakulov.strata.navigation.host

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.container
import io.github.nakulov.strata.navigation.screen.screen

const val PANEL_TAG = "panel"
const val PANEL_FEED_TAG = "feed"
const val PANEL_ITEM_KEY = 7L

// Панель — только пока виден корень вкладки: у элемента на всё окно её нет.
fun makePanelScreens(): Screens {
    return Screens(
        setOf(
            container<TestRoute.Tabs>(tabsFunction = { _ -> listOf(TestRoute.Feed) }) { _, scope ->
                Column {
                    if (scope.activeTab in scope.shownRoutes) {
                        BasicText(
                            text = "Панель",
                            modifier = Modifier.containerPanel(scope)
                                .fillMaxWidth()
                                .testTag(PANEL_TAG),
                        )
                    }
                    scope.Content()
                }
            },
            screen<TestRoute.Feed> { _ ->
                BasicText(
                    text = "Лента",
                    modifier = Modifier.fillMaxWidth()
                        .testTag(PANEL_FEED_TAG),
                )
            },
            screen<TestRoute.Item> { _ -> BasicText(text = "Элемент", modifier = Modifier.fillMaxWidth()) },
        ),
    )
}

fun makePanelPushItem(): NavigationCommand.StackCommand {
    return NavigationCommand.OnChild(
        command = NavigationCommand.Push(route = TestRoute.Item(id = PANEL_ITEM_KEY)),
    )
}

fun makePanelPopItem(): NavigationCommand.StackCommand {
    return NavigationCommand.OnChild(command = NavigationCommand.Pop())
}
