// Файл данных одной спеки: фабрики экранов, команд и ожиданий — по функции на сценарий, дробить файл нечем.
@file:Suppress("TooManyFunctions")

package io.github.nakulov.strata.navigation.host

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.nakulov.strata.navigation.TestResult
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.screen.DialogPresentation
import io.github.nakulov.strata.navigation.screen.LocalParentStoreOwner
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.StackBack
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.github.nakulov.strata.navigation.screen.container
import io.github.nakulov.strata.navigation.screen.screen
import kotlinx.serialization.serializer

const val HOST_HOME_LABEL = "Главный"
const val HOST_ITEM_LABEL = "Элемент"
const val HOST_PICKER_LABEL = "Выбор"
const val HOST_ITEM_KEY = 7L
const val HOST_FIRST_SHOW = 1
const val HOST_SECOND_SHOW = 2
const val HOST_ONE_ENTRY = 1
const val HOST_FORWARD = "forward"
const val HOST_BACKWARD = "backward"
const val HOST_PREDICTIVE_BACK = "predictive-back"
const val HOST_OWN_FORWARD = "own-forward"
const val HOST_OWN_BACKWARD = "own-backward"
const val HOST_OWN_PREDICTIVE_BACK = "own-predictive-back"
const val HOST_HALF_SWIPE = 0.5f
const val HOST_NO_NODES = 0
const val HOST_ONE_NODE = 1
const val HOST_FEED_LABEL = "Лента"
const val HOST_PROFILE_LABEL = "Профиль"
const val HOST_OUTER_SHELL_TAG = "outer-shell"
const val HOST_INNER_SHELL_TAG = "inner-shell"
const val HOST_SLIDE_MILLIS = 400
const val HOST_HALF_SLIDE_MILLIS = 200L
const val HOST_OUTER_PANEL_TAG = "outer-panel"
const val HOST_INNER_PANEL_TAG = "inner-panel"
const val HOST_OUTER_SHELL_LABEL = "Внешний"
const val HOST_INNER_SHELL_LABEL = "Внутренний"

// Подпись вкладки в ContainerTestShell — имя маршрута-объекта.
const val HOST_FEED_TAB = "Feed"
const val HOST_PROFILE_TAB = "Profile"
const val HOST_COMPOSE_DIALOG_TEXT = "Обычный диалог"

fun makeHostPickedResult(): TestResult {
    return TestResult.Picked(id = HOST_ITEM_KEY)
}

fun makeOpenPickerCommand(): NavigationCommand.StackCommand {
    return NavigationCommand.Push(route = TestRoute.Picker)
}

fun makeOpenItemCommand(): NavigationCommand.StackCommand {
    return NavigationCommand.Push(route = TestRoute.Item(id = HOST_ITEM_KEY))
}

fun makeCloseToHomeCommand(): NavigationCommand.StackCommand {
    return NavigationCommand.PopTo(routeClass = TestRoute.Home::class)
}

fun makeOneEntryRequests(): Set<Int> {
    return setOf(HOST_ONE_ENTRY)
}

fun makeCalledTransitions(): Set<String> {
    return setOf(HOST_FORWARD, HOST_BACKWARD)
}

// Переходы запоминают, какие из них спросил Nav3: множество, а не счётчик — число вызовов зависит от перекомпозиций.
fun makeHostTransitions(calledTransitions: MutableSet<String>): StrataTransitions {
    return StrataTransitions(
        forwardFunction = {
            calledTransitions += HOST_FORWARD
            makeHostFade()
        },
        backwardFunction = {
            calledTransitions += HOST_BACKWARD
            makeHostFade()
        },
        predictiveBackFunction = { _ ->
            calledTransitions += HOST_PREDICTIVE_BACK
            makeHostFade()
        },
    )
}

// Свой переход экрана: записывает вызовы в то же множество, что и переход хоста.
fun makeOwnTransitions(calledTransitions: MutableSet<String>): StrataTransitions {
    return StrataTransitions(
        forwardFunction = {
            calledTransitions += HOST_OWN_FORWARD
            makeHostFade()
        },
        backwardFunction = {
            calledTransitions += HOST_OWN_BACKWARD
            makeHostFade()
        },
        predictiveBackFunction = { _ ->
            calledTransitions += HOST_OWN_PREDICTIVE_BACK
            makeHostFade()
        },
    )
}

fun makeCalledOwnTransitions(): Set<String> {
    return setOf(HOST_OWN_FORWARD, HOST_OWN_BACKWARD)
}

fun makeCalledOwnGesture(): Set<String> {
    return setOf(HOST_OWN_FORWARD, HOST_OWN_PREDICTIVE_BACK)
}

fun makeCalledTabTransitions(): Set<String> {
    return setOf(HOST_FORWARD)
}

// Главный экран — с переходом хоста, элемент — со своим.
fun makeOwnItemScreens(events: HostEvents, itemTransitions: StrataTransitions): Screens {
    return Screens(
        setOf(
            screen<TestRoute.Home> { _ ->
                RouteTestScreen(
                    HOST_HOME_LABEL,
                    makeOpenItemCommand(),
                    events,
                )
            },
            makeOwnItemScreen(events, itemTransitions),
        ),
    )
}

// Главный экран открывает элемент со своим переходом; выбор — диалог без своего перехода.
fun makeOwnDialogScreens(events: HostEvents, itemTransitions: StrataTransitions): Screens {
    return Screens(
        setOf(
            screen<TestRoute.Home> { _ ->
                RouteTestScreen(
                    HOST_HOME_LABEL,
                    makeOpenItemCommand(),
                    events,
                )
            },
            makeOwnItemScreen(events, itemTransitions),
            makeShellPickerScreen(events),
        ),
    )
}

// Обе вкладки — со своим переходом: смена вкладки их не открывает.
fun makeOwnTabsScreens(events: HostEvents, tabTransitions: StrataTransitions): Screens {
    return Screens(
        setOf(
            makeHostTabsContainer(),
            makeOwnFeedScreen(events, tabTransitions),
            makeOwnProfileScreen(events, tabTransitions),
        ),
    )
}

// Главный экран открывает мастер со своим переходом; у шага мастера перехода нет.
fun makeOwnFlowScreens(events: HostEvents, flowTransitions: StrataTransitions): Screens {
    return Screens(
        setOf(
            screen<TestRoute.Home> { _ ->
                RouteTestScreen(
                    HOST_HOME_LABEL,
                    NavigationCommand.Push(route = TestRoute.Flow(itemId = HOST_ITEM_KEY)),
                    events,
                )
            },
            makeOwnFlowContainer(flowTransitions),
            makeShellItemScreen(events),
        ),
    )
}

private fun makeOwnFlowContainer(flowTransitions: StrataTransitions): ScreenFactory<TestRoute.Flow> {
    return container<TestRoute.Flow>(
        startRouteFunction = { route -> TestRoute.Item(id = route.itemId) },
        transitions = flowTransitions,
    ) { _, scope ->
        ContainerTestShell(
            scope = scope,
            tag = HOST_INNER_SHELL_TAG,
            tabCommand = NavigationCommand.SelectStack(stack = TestRoute.Item(id = HOST_ITEM_KEY)),
            panelTag = HOST_INNER_PANEL_TAG,
        )
    }
}

private fun makeOwnItemScreen(events: HostEvents, itemTransitions: StrataTransitions): ScreenFactory<TestRoute.Item> {
    return object : ScreenFactory<TestRoute.Item>(
        routeClass = TestRoute.Item::class,
        routeSerializer = serializer<TestRoute.Item>(),
        transitions = itemTransitions,
    ) {

        @Composable
        override fun Content(route: TestRoute.Item) {
            RouteTestScreen(
                HOST_ITEM_LABEL,
                NavigationCommand.Pop(),
                events,
            )
        }
    }
}

private fun makeOwnFeedScreen(events: HostEvents, tabTransitions: StrataTransitions): ScreenFactory<TestRoute.Feed> {
    return object : ScreenFactory<TestRoute.Feed>(
        routeClass = TestRoute.Feed::class,
        routeSerializer = serializer<TestRoute.Feed>(),
        transitions = tabTransitions,
    ) {

        @Composable
        override fun Content(route: TestRoute.Feed) {
            RouteTestScreen(
                HOST_FEED_LABEL,
                makeSelectStackCommand(TestRoute.Profile),
                events,
            )
        }
    }
}

private fun makeOwnProfileScreen(
    events: HostEvents,
    tabTransitions: StrataTransitions,
): ScreenFactory<TestRoute.Profile> {
    return object : ScreenFactory<TestRoute.Profile>(
        routeClass = TestRoute.Profile::class,
        routeSerializer = serializer<TestRoute.Profile>(),
        transitions = tabTransitions,
    ) {

        @Composable
        override fun Content(route: TestRoute.Profile) {
            RouteTestScreen(
                HOST_PROFILE_LABEL,
                makeSelectStackCommand(TestRoute.Feed),
                events,
            )
        }
    }
}

// Сдвиг вбок: посреди перехода оболочки старой и новой сцены смещены — панель без общего элемента уехала бы с ними.
fun makeHostSlideTransitions(): StrataTransitions {
    return StrataTransitions(
        forwardFunction = { makeHostSlide() },
        backwardFunction = { makeHostSlide() },
        predictiveBackFunction = { _ -> makeHostSlide() },
    )
}

private fun makeHostSlide(): ContentTransform {
    val spec = tween<IntOffset>(durationMillis = HOST_SLIDE_MILLIS)
    val enter = slideInHorizontally(animationSpec = spec, initialOffsetX = { fullWidth -> fullWidth })
    val exit = slideOutHorizontally(animationSpec = spec, targetOffsetX = { fullWidth -> -fullWidth })
    return enter togetherWith exit
}

// homeCommand — что открывает главный экран: диалог выбора или полноэкранный элемент.
fun makeHostScreens(events: HostEvents, homeCommand: NavigationCommand): Screens {
    return makeScreens(events, homeCommand, NavigationCommand.Pop())
}

// Главный экран открывает элемент, элемент открывает такой же элемент: два равных маршрута подряд.
fun makeRepeatedItemScreens(events: HostEvents): Screens {
    return makeScreens(events, makeOpenItemCommand(), makeOpenItemCommand())
}

fun makeHostLifecycleScreens(events: HostEvents): Screens {
    return Screens(setOf(screen<TestRoute.Home> { _ -> HostLifecycleScreen(events) }))
}

// Главный экран открывает элемент; элемент держит обычный Compose Dialog, а не запись-диалог стека.
fun makeHostComposeDialogScreens(events: HostEvents): Screens {
    return Screens(
        setOf(
            screen<TestRoute.Home> { _ ->
                RouteTestScreen(
                    HOST_HOME_LABEL,
                    makeOpenItemCommand(),
                    events,
                )
            },
            screen<TestRoute.Item> { _ -> ComposeDialogTestScreen(HOST_ITEM_LABEL, events) },
        ),
    )
}

// Лента и профиль — вкладки контейнера; каждая по клику выбирает другую вкладку через контейнер (OnParent).
fun makeHostTabsScreens(events: HostEvents): Screens {
    return Screens(
        setOf(
            makeHostTabsContainer(),
            screen<TestRoute.Feed> { _ ->
                RouteTestScreen(
                    HOST_FEED_LABEL,
                    makeSelectStackCommand(TestRoute.Profile),
                    events,
                )
            },
            screen<TestRoute.Profile> { _ ->
                RouteTestScreen(
                    HOST_PROFILE_LABEL,
                    makeSelectStackCommand(TestRoute.Feed),
                    events,
                )
            },
        ),
    )
}

// Главный экран открывает контейнер из ленты и профиля; лента по клику выбирает профиль.
fun makeHostStackBackScreens(events: HostEvents, stackBack: StackBack): Screens {
    return Screens(
        setOf(
            makeStackBackHomeScreen(events),
            makeStackBackContainer(stackBack),
            makeStackBackFeedScreen(events),
            screen<TestRoute.Profile> { _ ->
                RouteTestScreen(
                    HOST_PROFILE_LABEL,
                    makeSelectStackCommand(TestRoute.Feed),
                    events,
                )
            },
        ),
    )
}

// То же, но у профиля свой обработчик «назад».
fun makeHostOwnBackScreens(events: HostEvents): Screens {
    return Screens(
        setOf(
            makeStackBackHomeScreen(events),
            makeStackBackContainer(StackBack.ToStart),
            makeStackBackFeedScreen(events),
            screen<TestRoute.Profile> { _ ->
                AppBackHandler(events)
                RouteTestScreen(
                    HOST_PROFILE_LABEL,
                    makeSelectStackCommand(TestRoute.Feed),
                    events,
                )
            },
        ),
    )
}

private fun makeStackBackHomeScreen(events: HostEvents): ScreenFactory<TestRoute.Home> {
    return screen<TestRoute.Home> { _ ->
        RouteTestScreen(
            HOST_HOME_LABEL,
            NavigationCommand.Push(route = TestRoute.Tabs),
            events,
        )
    }
}

private fun makeStackBackFeedScreen(events: HostEvents): ScreenFactory<TestRoute.Feed> {
    return screen<TestRoute.Feed> { _ ->
        RouteTestScreen(
            HOST_FEED_LABEL,
            makeSelectStackCommand(TestRoute.Profile),
            events,
        )
    }
}

private fun makeStackBackContainer(stackBack: StackBack): ScreenFactory<TestRoute.Tabs> {
    return container<TestRoute.Tabs>(
        stacksFunction = { _ -> listOf(TestRoute.Feed, TestRoute.Profile) },
        stackBack = stackBack,
    ) { _, scope -> scope.Content() }
}

// Вкладки в оболочке: лента открывает вложенный контейнер, профиль — диалог; оболочка по клику выбирает профиль.
fun makeHostShellScreens(events: HostEvents): Screens {
    return Screens(
        setOf(
            makeOuterShellContainer(),
            makeInnerShellContainer(),
            makeShellFeedScreen(events),
            makeShellProfileScreen(events),
            makeShellItemScreen(events),
            makeShellPickerScreen(events),
        ),
    )
}

// Лента во внешнем контейнере открывает вложенный, элемент — во вложенном; хранилище контейнера — из хоста.
fun makeHostParentScreens(events: HostEvents): Screens {
    return Screens(
        setOf(
            makeOuterParentContainer(),
            makeInnerParentContainer(),
            screen<TestRoute.Feed> { _ ->
                StepTestScreen(
                    label = HOST_FEED_LABEL,
                    parent = LocalParentStoreOwner.current,
                    command = NavigationCommand.Push(route = TestRoute.Flow(itemId = HOST_ITEM_KEY)),
                    events = events,
                )
            },
            screen<TestRoute.Item> { _ ->
                StepTestScreen(
                    label = HOST_ITEM_LABEL,
                    parent = LocalParentStoreOwner.current,
                    command = NavigationCommand.Pop(),
                    events = events,
                )
            },
        ),
    )
}

// Мастер: элемент — полноэкранный шаг, открывает выбор — шаг-диалог в том же стеке; оба берут ViewModel оболочки.
fun makeHostWizardScreens(events: HostEvents): Screens {
    return Screens(
        setOf(
            makeInnerParentContainer(),
            screen<TestRoute.Item> { _, parent ->
                StepTestScreen(
                    label = HOST_ITEM_LABEL,
                    parent = parent,
                    command = makeOpenPickerCommand(),
                    events = events,
                )
            },
            screen<TestRoute.Picker>(presentation = DialogPresentation()) { _, parent ->
                StepTestScreen(
                    label = HOST_PICKER_LABEL,
                    parent = parent,
                    command = NavigationCommand.Pop(),
                    events = events,
                )
            },
        ),
    )
}

// Оболочка создаёт ViewModel в хранилище записи-контейнера раньше слота, как StrataScreen контейнера.
private fun makeOuterParentContainer(): ScreenFactory<TestRoute.Tabs> {
    return container<TestRoute.Tabs>(startRouteFunction = { _ -> TestRoute.Feed }) { _, scope ->
        viewModel { ShellTestViewModel(label = HOST_OUTER_SHELL_LABEL) }
        scope.Content()
    }
}

private fun makeInnerParentContainer(): ScreenFactory<TestRoute.Flow> {
    return container<TestRoute.Flow>(startRouteFunction = { route -> TestRoute.Item(id = route.itemId) }) { _, scope ->
        viewModel { ShellTestViewModel(label = HOST_INNER_SHELL_LABEL) }
        scope.Content()
    }
}

private fun makeOuterShellContainer(): ScreenFactory<TestRoute.Tabs> {
    return container<TestRoute.Tabs>(stacksFunction = { _ -> listOf(TestRoute.Feed, TestRoute.Profile) }) { _, scope ->
        ContainerTestShell(
            scope = scope,
            tag = HOST_OUTER_SHELL_TAG,
            tabCommand = NavigationCommand.SelectStack(stack = TestRoute.Profile),
            panelTag = HOST_OUTER_PANEL_TAG,
        )
    }
}

private fun makeInnerShellContainer(): ScreenFactory<TestRoute.Flow> {
    return container<TestRoute.Flow>(startRouteFunction = { route -> TestRoute.Item(id = route.itemId) }) { _, scope ->
        ContainerTestShell(
            scope = scope,
            tag = HOST_INNER_SHELL_TAG,
            tabCommand = NavigationCommand.SelectStack(stack = TestRoute.Item(id = HOST_ITEM_KEY)),
            panelTag = HOST_INNER_PANEL_TAG,
        )
    }
}

private fun makeShellFeedScreen(events: HostEvents): ScreenFactory<TestRoute.Feed> {
    return screen<TestRoute.Feed> { _ ->
        RouteTestScreen(
            HOST_FEED_LABEL,
            NavigationCommand.Push(route = TestRoute.Flow(itemId = HOST_ITEM_KEY)),
            events,
        )
    }
}

private fun makeShellProfileScreen(events: HostEvents): ScreenFactory<TestRoute.Profile> {
    return screen<TestRoute.Profile> { _ ->
        RouteTestScreen(
            HOST_PROFILE_LABEL,
            makeOpenPickerCommand(),
            events,
        )
    }
}

// Элемент открывает такой же элемент: переход внутри вкладки вложенного контейнера.
private fun makeShellItemScreen(events: HostEvents): ScreenFactory<TestRoute.Item> {
    return screen<TestRoute.Item> { _ ->
        RouteTestScreen(
            HOST_ITEM_LABEL,
            makeOpenItemCommand(),
            events,
        )
    }
}

private fun makeShellPickerScreen(events: HostEvents): ScreenFactory<TestRoute.Picker> {
    return screen<TestRoute.Picker, TestResult>(presentation = DialogPresentation()) { _ ->
        RouteTestScreen(
            HOST_PICKER_LABEL,
            NavigationCommand.Pop(result = makeHostPickedResult()),
            events,
        )
    }
}

private fun makeSelectStackCommand(stack: TestRoute): NavigationCommand {
    return NavigationCommand.OnParent(command = NavigationCommand.SelectStack(stack = stack))
}

private fun makeHostTabsContainer(): ScreenFactory<TestRoute.Tabs> {
    return container<TestRoute.Tabs>(stacksFunction = { _ -> listOf(TestRoute.Feed, TestRoute.Profile) }) { _, scope ->
        scope.Content()
    }
}

private fun makeHostFade(): ContentTransform {
    return fadeIn() togetherWith fadeOut()
}

private fun makeScreens(
    events: HostEvents,
    homeCommand: NavigationCommand,
    itemCommand: NavigationCommand,
): Screens {
    return Screens(
        setOf(
            screen<TestRoute.Home> { _ ->
                RouteTestScreen(
                    HOST_HOME_LABEL,
                    homeCommand,
                    events,
                )
            },
            screen<TestRoute.Item> { _ ->
                RouteTestScreen(
                    HOST_ITEM_LABEL,
                    itemCommand,
                    events,
                )
            },
            screen<TestRoute.Picker, TestResult>(presentation = DialogPresentation()) { _ ->
                RouteTestScreen(
                    HOST_PICKER_LABEL,
                    NavigationCommand.Pop(result = makeHostPickedResult()),
                    events,
                )
            },
        ),
    )
}
