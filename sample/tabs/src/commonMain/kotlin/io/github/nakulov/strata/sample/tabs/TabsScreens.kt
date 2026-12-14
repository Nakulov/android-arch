package io.github.nakulov.strata.sample.tabs

import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.container
import io.github.nakulov.strata.navigation.screen.screen

private const val FIRST_TAB = "Первая"
private const val SECOND_TAB = "Вторая"
private const val ROOT_DEPTH = 0

/**
 * Экраны примера «вкладки» для `Screens` приложения; пример открывается маршрутом [TabsRoute.Container]: две вкладки
 * со своими стеками, панель вкладок и диалог из вкладки.
 */
fun createTabsScreens(): Set<ScreenFactory<*>> {
    return setOf(
        createContainer(),
        screen<TabsRoute.Page> { route -> TabPage(route) },
        screen<TabsRoute.Note>(presentation = DialogPresentation()) { _ -> NoteDialog() },
    )
}

private fun createContainer(): ScreenFactory<TabsRoute.Container> {
    return container<TabsRoute.Container>(
        tabsFunction = { _ ->
            listOf(
                TabsRoute.Page(title = FIRST_TAB, depth = ROOT_DEPTH),
                TabsRoute.Page(title = SECOND_TAB, depth = ROOT_DEPTH),
            )
        },
    ) { _, scope -> TabsShell(scope) }
}
