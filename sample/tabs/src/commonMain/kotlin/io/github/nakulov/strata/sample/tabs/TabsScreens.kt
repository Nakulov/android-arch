package io.github.nakulov.strata.sample.tabs

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.github.nakulov.strata.navigation.screen.container
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.tabs.note.NoteScreen
import io.github.nakulov.strata.sample.tabs.note.router.NoteRoute
import io.github.nakulov.strata.sample.tabs.page.PageScreen
import io.github.nakulov.strata.sample.tabs.page.router.PageRoute
import io.github.nakulov.strata.sample.tabs.shell.TabsShellScreen
import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabItem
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
        createContainer(listOf(createTabItem(FIRST_TAB), createTabItem(SECOND_TAB))),
        screen<PageRoute>(transitions = createPageTransitions()) { route ->
            val pageScreen = remember { PageScreen(route) }
            pageScreen.Content()
        },
        screen<NoteRoute>(presentation = DialogPresentation()) { _ ->
            val noteScreen = remember { NoteScreen() }
            noteScreen.Content()
        },
    )
}

// Один список на вкладки контейнера и на надписи панели: разойтись они не могут.
private fun createContainer(tabs: List<TabItem>): ScreenFactory<TabsRoute> {
    return container<TabsRoute>(stacksFunction = { _ -> tabs.map { item -> item.route } }) { _, scope ->
        val shellScreen = remember { TabsShellScreen(tabs) }
        shellScreen.Content(scope)
    }
}

// Страница — и корень вкладки, и экран внутри неё: вглубь она выезжает сбоку, а смена вкладки остаётся переходом хоста.
private fun createPageTransitions(): StrataTransitions {
    return StrataTransitions(
        forwardFunction = {
            slideInHorizontally(initialOffsetX = { fullWidth -> fullWidth }) togetherWith fadeOut()
        },
        backwardFunction = { createPageClosing() },
        predictiveBackFunction = { _ -> createPageClosing() },
    )
}

private fun createPageClosing(): ContentTransform {
    return fadeIn() togetherWith slideOutHorizontally(targetOffsetX = { fullWidth -> fullWidth })
}

private fun createTabItem(title: String): TabItem {
    return TabItem(title = title, route = PageRoute(title = title, depth = ROOT_DEPTH))
}
