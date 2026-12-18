package io.github.nakulov.strata.sample.list.detail

import io.github.nakulov.strata.navigation.adaptive.presentation.DetailPanePresentation
import io.github.nakulov.strata.navigation.adaptive.presentation.ListPanePresentation
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.container
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.list.detail.detail.EmptyItem
import io.github.nakulov.strata.sample.list.detail.detail.ItemDetail
import io.github.nakulov.strata.sample.list.detail.detail.ItemSettings
import io.github.nakulov.strata.sample.list.detail.list.ItemList
import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute
import io.github.nakulov.strata.sample.list.detail.shell.ListDetailShell

private const val FIRST_TAB = "Первый список"
private const val SECOND_TAB = "Второй список"

/**
 * Экраны примера «список + деталь» для `Screens` приложения; пример открывается маршрутом
 * [ListDetailRoute.Container]: две вкладки со списками, деталь и её настройки — справа на широком окне. Хосту нужна
 * стратегия `rememberListDetailStrategy()`, без неё экраны открываются по одному.
 */
fun createListDetailScreens(): Set<ScreenFactory<*>> {
    return setOf(
        createContainer(),
        screen<ListDetailRoute.Items>(presentation = ListPanePresentation { EmptyItem() }) { route ->
            ItemList(route.title)
        },
        screen<ListDetailRoute.Item>(presentation = DetailPanePresentation) { route -> ItemDetail(route.id) },
        screen<ListDetailRoute.Settings>(presentation = DetailPanePresentation) { _ -> ItemSettings() },
    )
}

private fun createContainer(): ScreenFactory<ListDetailRoute.Container> {
    return container<ListDetailRoute.Container>(
        tabsFunction = { _ ->
            listOf(ListDetailRoute.Items(title = FIRST_TAB), ListDetailRoute.Items(title = SECOND_TAB))
        },
    ) { _, scope -> ListDetailShell(scope) }
}
