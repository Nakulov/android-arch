package io.github.nakulov.strata.navigation.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.navigation3.scene.SceneStrategy
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.host.PairSceneStrategy

const val SCOPE_ITEM_KEY = 7L
const val SCOPE_SHOWN_FEED = "Вкладки: [Feed]"
const val SCOPE_SHOWN_ITEM = "Вкладки: [Item(id=7)]"
const val SCOPE_SHOWN_PAIR = "Вкладки: [Feed, Item(id=7)]"
const val SCOPE_SHOWN_FLOW = "Вкладки: [Flow(itemId=7)]"
const val SCOPE_SHOWN_STEP = "Мастер: [Item(id=7)]"
const val SCOPE_ITEM_SCREEN = "Элемент"
const val SCOPE_PICKER_SCREEN = "Выбор"

// Оболочки подписывают себя показанными маршрутами: вкладки и мастер — вложенный контейнер.
fun makeScopeScreens(): Screens {
    return Screens(
        setOf(
            container<TestRoute.Tabs>(tabsFunction = { _ -> listOf(TestRoute.Feed) }) { _, scope ->
                Column {
                    BasicText(text = "Вкладки: ${scope.shownRoutes}")
                    scope.Content()
                }
            },
            container<TestRoute.Flow>(
                tabsFunction = { route -> listOf(TestRoute.Item(id = route.itemId)) },
            ) { _, scope ->
                Column {
                    BasicText(text = "Мастер: ${scope.shownRoutes}")
                    scope.Content()
                }
            },
            screen<TestRoute.Feed> { _ -> BasicText(text = "Лента") },
            screen<TestRoute.Item> { _ -> BasicText(text = SCOPE_ITEM_SCREEN) },
            screen<TestRoute.Picker>(presentation = DialogPresentation()) { _ ->
                BasicText(text = SCOPE_PICKER_SCREEN)
            },
        ),
    )
}

fun makeScopePairStrategies(): List<SceneStrategy<Route>> {
    return listOf(PairSceneStrategy())
}

fun makeScopePushItem(): NavigationCommand.StackCommand {
    return NavigationCommand.OnChild(command = NavigationCommand.Push(route = TestRoute.Item(id = SCOPE_ITEM_KEY)))
}

fun makeScopePushFlow(): NavigationCommand.StackCommand {
    return NavigationCommand.OnChild(command = NavigationCommand.Push(route = TestRoute.Flow(itemId = SCOPE_ITEM_KEY)))
}

fun makeScopePushDialog(): NavigationCommand.StackCommand {
    return NavigationCommand.OnChild(command = NavigationCommand.Push(route = TestRoute.Picker))
}
