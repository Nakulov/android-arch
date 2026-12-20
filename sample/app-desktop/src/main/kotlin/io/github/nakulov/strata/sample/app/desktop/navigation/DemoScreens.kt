package io.github.nakulov.strata.sample.app.desktop.navigation

import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.sample.home.createHomeScreens
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeItem
import io.github.nakulov.strata.sample.list.detail.createListDetailScreens
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailRoute
import io.github.nakulov.strata.sample.palette.createPaletteScreens
import io.github.nakulov.strata.sample.palette.main.router.PaletteRoute
import io.github.nakulov.strata.sample.picker.createPickerContract
import io.github.nakulov.strata.sample.picker.createPickerScreens
import io.github.nakulov.strata.sample.sheet.createSheetScreens
import io.github.nakulov.strata.sample.sheet.home.router.SheetHomeRoute
import io.github.nakulov.strata.sample.tabs.createTabsScreens
import io.github.nakulov.strata.sample.tabs.shell.router.TabsRoute
import io.github.nakulov.strata.sample.windows.createWindowsScreens
import io.github.nakulov.strata.sample.windows.main.router.WindowOpener
import io.github.nakulov.strata.sample.windows.main.router.WindowsRoute
import io.github.nakulov.strata.sample.wizard.createWizardScreens
import io.github.nakulov.strata.sample.wizard.shell.router.WizardRoute

// opener открывает окна примера «окна»; logger — куда страницы этого примера пишут очистку своих ViewModel.
fun createDemoScreens(opener: WindowOpener, logger: StrataNavigationLogger): Screens {
    // Контракт выбора приложение собирает само: палитра видит только api выбора.
    val moduleScreens = createPickerScreens() + createPaletteScreens(createPickerContract())
    val sampleScreens = createTabsScreens() + createWizardScreens() + createSheetScreens() +
        createListDetailScreens() + createWindowsScreens(opener, logger)
    return Screens(createHomeScreens(createHomeItems()) + sampleScreens + moduleScreens)
}

private fun createHomeItems(): List<HomeItem> {
    return listOf(
        HomeItem(
            id = "tabs",
            title = "Пример: вкладки",
            route = TabsRoute,
        ),
        HomeItem(
            id = "wizard",
            title = "Пример: мастер",
            route = WizardRoute,
        ),
        HomeItem(
            id = "modules",
            title = "Пример: между модулями",
            route = PaletteRoute,
        ),
        HomeItem(
            id = "sheet",
            title = "Пример: sheet",
            route = SheetHomeRoute,
        ),
        HomeItem(
            id = "list_detail",
            title = "Пример: список и деталь",
            route = ListDetailRoute,
        ),
        HomeItem(
            id = "windows",
            title = "Пример: окна",
            route = WindowsRoute,
        ),
    )
}
