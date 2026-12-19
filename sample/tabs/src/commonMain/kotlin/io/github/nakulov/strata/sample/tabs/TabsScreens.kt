package io.github.nakulov.strata.sample.tabs

import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.container
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.tabs.note.NoteScreen
import io.github.nakulov.strata.sample.tabs.note.router.NoteRoute
import io.github.nakulov.strata.sample.tabs.page.PageScreen
import io.github.nakulov.strata.sample.tabs.page.router.PageRoute
import io.github.nakulov.strata.sample.tabs.shell.router.TabsRoute

private const val FIRST_TAB = "Первая"
private const val SECOND_TAB = "Вторая"
private const val ROOT_DEPTH = 0

/**
 * Экраны примера «вкладки» для `Screens` приложения; пример открывается маршрутом [TabsRoute]: две вкладки
 * со своими стеками, панель вкладок и диалог из вкладки.
 */
fun createTabsScreens(): Set<ScreenFactory<*>> {
    return setOf(
        createContainer(),
        screen<PageRoute> { route ->
            val pageScreen = remember { PageScreen(route) }
            pageScreen.Content()
        },
        screen<NoteRoute>(presentation = DialogPresentation()) { _ ->
            val noteScreen = remember { NoteScreen() }
            noteScreen.Content()
        },
    )
}

private fun createContainer(): ScreenFactory<TabsRoute> {
    return container<TabsRoute>(
        tabsFunction = { _ ->
            listOf(
                PageRoute(title = FIRST_TAB, depth = ROOT_DEPTH),
                PageRoute(title = SECOND_TAB, depth = ROOT_DEPTH),
            )
        },
    ) { _, scope -> TabsShell(scope) }
}
