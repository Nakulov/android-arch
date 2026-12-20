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
import io.github.nakulov.strata.sample.list.detail.shell.ListDetailShell
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailRoute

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
        createContainer(),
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

private fun createContainer(): ScreenFactory<ListDetailRoute> {
    return container<ListDetailRoute>(
        tabsFunction = { _ -> listOf(ItemListRoute(title = FIRST_TAB), ItemListRoute(title = SECOND_TAB)) },
    ) { _, scope -> ListDetailShell(scope) }
}
