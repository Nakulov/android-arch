package io.github.nakulov.strata.sample.app.desktop.navigation

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.ResultType
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen

private const val ITEM_ID = 1L
private const val PICKED_ID = 42L
private const val HOME_TITLE = "Главный"
private const val ITEM_TITLE = "Элемент "
private const val PICKER_TITLE = "Выбор"
private const val OPEN_ITEM = "Открыть элемент "
private const val OPEN_PICKER = "Выбрать в диалоге"
private const val BACK = "Назад"
private const val PICK = "Выбрать "

fun createDemoScreens(): Screens {
    return Screens(setOf(createHomeScreen(), createItemScreen(), createPickerScreen()))
}

private fun createHomeScreen(): ScreenFactory<DemoRoute.Home> {
    return screen<DemoRoute.Home> { _ ->
        DemoScreen(
            title = HOME_TITLE,
            actions = mapOf(
                OPEN_ITEM + ITEM_ID to NavigationCommand.Push(route = DemoRoute.Item(id = ITEM_ID)),
                OPEN_PICKER to NavigationCommand.Push(route = DemoRoute.Picker),
            ),
        )
    }
}

private fun createItemScreen(): ScreenFactory<DemoRoute.Item> {
    return screen<DemoRoute.Item> { route ->
        DemoScreen(
            title = ITEM_TITLE + route.id,
            actions = mapOf(BACK to NavigationCommand.Pop()),
        )
    }
}

private fun createPickerScreen(): ScreenFactory<DemoRoute.Picker> {
    return screen<DemoRoute.Picker>(
        presentation = DialogPresentation(),
        result = ResultType.of<DemoResult>(),
    ) { _ ->
        DemoScreen(
            title = PICKER_TITLE,
            actions = mapOf(PICK + PICKED_ID to NavigationCommand.Pop(result = DemoResult(id = PICKED_ID))),
        )
    }
}
