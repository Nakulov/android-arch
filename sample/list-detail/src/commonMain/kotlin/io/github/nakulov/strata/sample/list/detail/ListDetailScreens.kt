package io.github.nakulov.strata.sample.list.detail

import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.adaptive.presentation.DetailPanePresentation
import io.github.nakulov.strata.navigation.adaptive.presentation.ListPanePresentation
import io.github.nakulov.strata.navigation.material3.presentation.BottomSheetPresentation
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.container
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.list.detail.api.model.FilterResult
import io.github.nakulov.strata.sample.list.detail.detail.ItemDetailScreen
import io.github.nakulov.strata.sample.list.detail.detail.router.ItemDetailRoute
import io.github.nakulov.strata.sample.list.detail.filter.ItemFilterScreen
import io.github.nakulov.strata.sample.list.detail.filter.router.ItemFilterRoute
import io.github.nakulov.strata.sample.list.detail.list.ItemListScreen
import io.github.nakulov.strata.sample.list.detail.list.router.ItemListRoute
import io.github.nakulov.strata.sample.list.detail.list.view.EmptyItem
import io.github.nakulov.strata.sample.list.detail.settings.ItemSettingsScreen
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRoute
import io.github.nakulov.strata.sample.list.detail.shell.ListDetailShellScreen
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.TabItem
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailRoute

private const val TAB_PREFIX = "Вкладка: "
private const val FIRST_TAB = "Первый список"
private const val SECOND_TAB = "Второй список"

/**
 * Экраны примера «список + деталь» для `Screens` приложения; пример открывается маршрутом [ListDetailRoute]:
 * две вкладки со списками, деталь и её настройки — справа на широком окне, фильтр списка — в sheet поверх обеих
 * панелей. Хосту нужны стратегии `rememberListDetailStrategy()` и `rememberBottomSheetStrategy()`: без первой экраны
 * открываются по одному, без второй фильтр займёт всё окно.
 */
fun createListDetailScreens(): Set<ScreenFactory<*>> {
    return setOf(
        createContainer(listOf(createTabItem(FIRST_TAB), createTabItem(SECOND_TAB))),
        screen<ItemListRoute>(presentation = ListPanePresentation { EmptyItem() }) { route ->
            val listScreen = remember { ItemListScreen(route) }
            listScreen.Content()
        },
        screen<ItemDetailRoute>(presentation = DetailPanePresentation) { route ->
            val detailScreen = remember { ItemDetailScreen(route) }
            detailScreen.Content()
        },
        screen<ItemSettingsRoute>(presentation = DetailPanePresentation) { _ ->
            val settingsScreen = remember { ItemSettingsScreen() }
            settingsScreen.Content()
        },
        screen<ItemFilterRoute, FilterResult>(presentation = BottomSheetPresentation()) { _ ->
            val filterScreen = remember { ItemFilterScreen() }
            filterScreen.Content()
        },
    )
}

// Один список на стеки контейнера и на надписи панели: разойтись они не могут.
private fun createContainer(tabs: List<TabItem>): ScreenFactory<ListDetailRoute> {
    return container<ListDetailRoute>(stacksFunction = { _ -> tabs.map { item -> item.route } }) { _, scope ->
        val shellScreen = remember { ListDetailShellScreen(tabs) }
        shellScreen.Content(scope)
    }
}

private fun createTabItem(title: String): TabItem {
    return TabItem(title = TAB_PREFIX + title, route = ItemListRoute(title = title))
}
