package io.github.nakulov.strata.sample.app.android.navigation

import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.activity
import io.github.nakulov.strata.sample.counter.createCounterScreens
import io.github.nakulov.strata.sample.counter.main.router.CounterRoute
import io.github.nakulov.strata.sample.home.createHomeScreens
import io.github.nakulov.strata.sample.home.main.feature.home.model.HomeItem
import io.github.nakulov.strata.sample.list.detail.createListDetailScreens
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailRoute
import io.github.nakulov.strata.sample.palette.createPaletteScreens
import io.github.nakulov.strata.sample.palette.main.router.PaletteRoute
import io.github.nakulov.strata.sample.picker.createPickerContract
import io.github.nakulov.strata.sample.picker.createPickerScreens
import io.github.nakulov.strata.sample.session.createSessionScreens
import io.github.nakulov.strata.sample.session.main.router.PaymentResult
import io.github.nakulov.strata.sample.session.main.router.PaymentRoute
import io.github.nakulov.strata.sample.sheet.createSheetScreens
import io.github.nakulov.strata.sample.sheet.home.router.SheetHomeRoute
import io.github.nakulov.strata.sample.tabs.createTabsScreens
import io.github.nakulov.strata.sample.tabs.shell.router.TabsRoute
import io.github.nakulov.strata.sample.wizard.createWizardScreens
import io.github.nakulov.strata.sample.wizard.shell.router.WizardRoute

fun createDemoScreens(): Screens {
    // Контракт выбора приложение собирает само: палитра видит только api выбора.
    val moduleScreens = createPickerScreens() + createPaletteScreens(createPickerContract()) + createCounterScreens()
    val sampleScreens = createTabsScreens() + createWizardScreens() + createSheetScreens() +
        createListDetailScreens() + createSessionScreens()
    // Чужие Activity — только в Android-приложении: общий код сессии видит лишь маршрут оплаты.
    val activityScreens = setOf(activity<PaymentRoute, PaymentResult>(contract = PaymentRouteContract()))
    return Screens(createHomeScreens(createHomeItems()) + sampleScreens + moduleScreens + activityScreens)
}

private fun createHomeItems(): List<HomeItem> {
    return listOf(
        HomeItem(
            id = "counter",
            title = "Экран Strata: счётчик",
            route = CounterRoute,
        ),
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
    )
}
