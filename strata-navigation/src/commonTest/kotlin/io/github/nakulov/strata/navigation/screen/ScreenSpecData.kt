package io.github.nakulov.strata.navigation.screen

import io.github.nakulov.strata.navigation.ITEM_KEY
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.TABS_ID
import io.github.nakulov.strata.navigation.TestResult
import io.github.nakulov.strata.navigation.TestRoute
import kotlinx.serialization.KSerializer
import kotlinx.serialization.serializer

// Общие данные ScreensSpec, ScreenBuilderSpec и ContainerBuilderSpec: сборщики проверяются на тех же фабриках,
// что регистрирует реестр.
fun makePickerScreen(): ScreenFactory<TestRoute.Picker> {
    return screen<TestRoute.Picker, TestResult> { _ -> }
}

fun makePickerStepScreen(): ScreenFactory<TestRoute.Picker> {
    return screen<TestRoute.Picker, TestResult> { _, _ -> }
}

fun makeTransitionScreen(): ScreenFactory<TestRoute.Home> {
    return screen<TestRoute.Home>(transitions = StrataTransitions.default) { _ -> }
}

fun makeTransitionStepScreen(): ScreenFactory<TestRoute.Home> {
    return screen<TestRoute.Home>(transitions = StrataTransitions.default) { _, _ -> }
}

fun makeTransitionPickerScreen(): ScreenFactory<TestRoute.Picker> {
    return screen<TestRoute.Picker, TestResult>(transitions = StrataTransitions.default) { _ -> }
}

fun makeTransitionPickerStepScreen(): ScreenFactory<TestRoute.Picker> {
    return screen<TestRoute.Picker, TestResult>(transitions = StrataTransitions.default) { _, _ -> }
}

fun makePickerRouteSerializer(): KSerializer<TestRoute.Picker> {
    return serializer<TestRoute.Picker>()
}

const val INVALID_STACKS_MESSAGE = "Стеки контейнера пусты или повторяются: Tabs"

// Мастер: первый шаг получает поле маршрута контейнера.
fun makeFlowContainer(): ScreenFactory<TestRoute.Flow> {
    return container<TestRoute.Flow, TestResult>(
        startRouteFunction = { route -> TestRoute.Item(id = route.itemId) },
    ) { _, _ -> }
}

fun makeTransitionSingleContainer(): ScreenFactory<TestRoute.Tabs> {
    return container<TestRoute.Tabs>(
        startRouteFunction = { _ -> TestRoute.Feed },
        transitions = StrataTransitions.default,
    ) { _, _ -> }
}

fun makeTransitionSingleFlowContainer(): ScreenFactory<TestRoute.Flow> {
    return container<TestRoute.Flow, TestResult>(
        startRouteFunction = { _ -> TestRoute.Feed },
        transitions = StrataTransitions.default,
    ) { _, _ -> }
}

fun makeTransitionContainer(): ScreenFactory<TestRoute.Tabs> {
    return container<TestRoute.Tabs>(
        stacksFunction = { _ -> listOf(TestRoute.Feed) },
        transitions = StrataTransitions.default,
    ) { _, _ -> }
}

fun makeTransitionFlowContainer(): ScreenFactory<TestRoute.Flow> {
    return container<TestRoute.Flow, TestResult>(
        stacksFunction = { _ -> listOf(TestRoute.Feed) },
        transitions = StrataTransitions.default,
    ) { _, _ -> }
}

fun makeCloseContainer(): ScreenFactory<TestRoute.Tabs> {
    return container<TestRoute.Tabs>(
        stacksFunction = { _ -> listOf(TestRoute.Feed, TestRoute.Profile) },
        stackBack = StackBack.Close,
    ) { _, _ -> }
}

fun makeCloseFlowContainer(): ScreenFactory<TestRoute.Flow> {
    return container<TestRoute.Flow, TestResult>(
        stacksFunction = { _ -> listOf(TestRoute.Feed, TestRoute.Profile) },
        stackBack = StackBack.Close,
    ) { _, _ -> }
}

fun makeFlowRoute(): TestRoute.Flow {
    return TestRoute.Flow(itemId = ITEM_KEY)
}

fun makeFlowStacks(): List<Route> {
    return listOf(TestRoute.Item(id = ITEM_KEY))
}

fun makeFlowRouteSerializer(): KSerializer<TestRoute.Flow> {
    return serializer<TestRoute.Flow>()
}

fun makeEmptyStacksContainer(): ScreenFactory<TestRoute.Tabs> {
    return container<TestRoute.Tabs>(stacksFunction = { _ -> emptyList() }) { _, _ -> }
}

fun makeRepeatedStacksContainer(): ScreenFactory<TestRoute.Tabs> {
    return container<TestRoute.Tabs>(stacksFunction = { _ -> listOf(TestRoute.Feed, TestRoute.Feed) }) { _, _ -> }
}

const val NO_CONTAINER_SCOPE_MESSAGE =
    "Нет области контейнера: оболочку рисует StrataNavHost — контейнер вызван вне хоста"
const val CONTAINER_SLOT = "slot"

// Оболочка рисует слот активного стека из области, которую дал хост.
fun makeSlotContainer(): ScreenFactory<TestRoute.Tabs> {
    return container<TestRoute.Tabs>(startRouteFunction = { _ -> TestRoute.Feed }) { _, scope ->
        scope.Content()
    }
}

// Область, как её даёт хост; слот отмечает, что его нарисовали.
fun makeSlotScope(shownSlots: MutableSet<String>): ContainerScope {
    return ContainerScope(
        containerId = TABS_ID,
        stacks = listOf(TestRoute.Feed),
        activeStack = TestRoute.Feed,
        shownRoutes = listOf(TestRoute.Feed),
        contentAction = { shownSlots += CONTAINER_SLOT },
    )
}

fun makeShownSlots(): Set<String> {
    return setOf(CONTAINER_SLOT)
}
