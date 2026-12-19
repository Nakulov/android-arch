package io.github.nakulov.strata.sample.app.android.navigation

import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.app.android.counter.main.CounterScreen
import io.github.nakulov.strata.sample.app.android.counter.main.view.ToastSavedCountNotice
import io.github.nakulov.strata.sample.counter.api.CounterPickerContract
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import io.github.nakulov.strata.sample.list.detail.createListDetailScreens
import io.github.nakulov.strata.sample.list.detail.navigation.ListDetailRoute
import io.github.nakulov.strata.sample.palette.createPaletteScreens
import io.github.nakulov.strata.sample.palette.main.router.PaletteRoute
import io.github.nakulov.strata.sample.picker.createPickerContract
import io.github.nakulov.strata.sample.picker.createPickerScreens
import io.github.nakulov.strata.sample.sheet.createSheetScreens
import io.github.nakulov.strata.sample.sheet.home.router.SheetHomeRoute
import io.github.nakulov.strata.sample.tabs.TabsRoute
import io.github.nakulov.strata.sample.tabs.createTabsScreens
import io.github.nakulov.strata.sample.wizard.createWizardScreens
import io.github.nakulov.strata.sample.wizard.shell.router.WizardRoute

private const val ITEM_ID = 1L
private const val PICKED_ID = 42L
private const val HOME_TITLE = "Главный"
private const val LOGIN_TITLE = "Вход: кнопка «Войти» на панели сверху"
private const val ITEM_TITLE = "Элемент "
private const val PICKER_TITLE = "Выбор"
private const val OPEN_ITEM = "Открыть элемент "
private const val OPEN_PICKER = "Выбрать в диалоге"
private const val BACK = "Назад"
private const val PICK = "Выбрать "
private const val OPEN_COUNTER = "Экран Strata: счётчик"
private const val OPEN_TABS_SAMPLE = "Пример: вкладки"
private const val OPEN_WIZARD_SAMPLE = "Пример: мастер"
private const val OPEN_MODULES_SAMPLE = "Пример: между модулями"
private const val OPEN_SHEET_SAMPLE = "Пример: sheet"
private const val OPEN_LIST_DETAIL_SAMPLE = "Пример: список и деталь"

fun createDemoScreens(): Screens {
    // Тип — явно: фабрики демо и примеров — одно множество ScreenFactory<*>.
    val demoScreens: Set<ScreenFactory<*>> = setOf(
        createLoginScreen(),
        createHomeScreen(),
        createItemScreen(),
        createPickerScreen(),
        createCounterPickerScreen(),
        createCounterScreen(),
    )
    // Контракт выбора приложение собирает само: палитра видит только api выбора.
    val moduleScreens = createPickerScreens() + createPaletteScreens(createPickerContract())
    val sampleScreens = createTabsScreens() + createWizardScreens() + createSheetScreens() +
        createListDetailScreens()
    return Screens(demoScreens + sampleScreens + moduleScreens)
}

private fun createHomeScreen(): ScreenFactory<DemoRoute.Home> {
    return screen<DemoRoute.Home> { _ ->
        DemoScreen(
            title = HOME_TITLE,
            actions = mapOf(
                OPEN_ITEM + ITEM_ID to NavigationCommand.Push(route = DemoRoute.Item(id = ITEM_ID)),
                OPEN_PICKER to NavigationCommand.Push(route = DemoRoute.Picker),
                OPEN_COUNTER to NavigationCommand.Push(route = DemoRoute.Counter),
                OPEN_TABS_SAMPLE to NavigationCommand.Push(route = TabsRoute.Container),
                OPEN_WIZARD_SAMPLE to NavigationCommand.Push(route = WizardRoute),
                OPEN_MODULES_SAMPLE to NavigationCommand.Push(route = PaletteRoute),
                OPEN_SHEET_SAMPLE to NavigationCommand.Push(route = SheetHomeRoute),
                OPEN_LIST_DETAIL_SAMPLE to NavigationCommand.Push(route = ListDetailRoute.Container),
            ),
        )
    }
}

private fun createLoginScreen(): ScreenFactory<DemoRoute.Login> {
    return screen<DemoRoute.Login> { _ ->
        DemoScreen(title = LOGIN_TITLE, actions = emptyMap())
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
    return screen<DemoRoute.Picker, DemoResult>(presentation = DialogPresentation()) { _ ->
        DemoScreen(
            title = PICKER_TITLE,
            actions = mapOf(PICK + PICKED_ID to NavigationCommand.Pop(result = DemoResult(id = PICKED_ID))),
        )
    }
}

// Выбор числа для счётчика: тот же диалог, что у главного экрана, но с результатом контракта счётчика.
private fun createCounterPickerScreen(): ScreenFactory<DemoRoute.CounterPicker> {
    return screen<DemoRoute.CounterPicker, CounterPickerResult>(presentation = DialogPresentation()) { _ ->
        DemoScreen(
            title = PICKER_TITLE,
            actions = mapOf(
                PICK + PICKED_ID to NavigationCommand.Pop(result = CounterPickerResult(id = PICKED_ID)),
            ),
        )
    }
}

// Экран — в remember: при перекомпоновке родителя View не создаётся заново.
private fun createCounterScreen(): ScreenFactory<DemoRoute.Counter> {
    val picker = CounterPickerContract { _ -> DemoRoute.CounterPicker }
    return screen<DemoRoute.Counter> { _ ->
        val context = LocalContext.current
        val counterScreen = remember(context) { CounterScreen(picker, ToastSavedCountNotice(context)) }
        counterScreen.Content()
    }
}
