package io.github.nakulov.strata.navigation.screen

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.serializer
import kotlin.jvm.JvmName

/**
 * Описывает контейнер с несколькими стеками: экран, внутри которого открываются другие экраны.
 *
 * ### Когда
 * Нужны вкладки с общей панелью или список разделов, и у каждого раздела свои открытые экраны. Для мастера и других
 * контейнеров с одним стеком есть форма с `startRouteFunction`.
 *
 * ### Как работает
 * Контейнер рисует только оболочку, например панель вкладок и общий заголовок. Экран активного стека появляется там,
 * где оболочка вызвала `scope.Content()`. Контейнер всегда занимает всё окно.
 *
 * Все стеки создаются сразу при открытии контейнера, показан первый. Пустой список или повтор в нём — ошибка
 * [IllegalArgumentException] при открытии контейнера.
 *
 * ### Пример
 * ```
 * container<HomeRoute>(
 *     stacksFunction = { _ -> listOf(SearchRoute, FavoritesRoute) },
 * ) { _, scope -> HomeShell(scope) }
 * ```
 *
 * @param R маршрут контейнера
 * @param stacksFunction по маршруту контейнера возвращает маршруты первых экранов, по одному на стек; первый стек —
 * стартовый
 * @param stackBack куда ведёт «назад» с первого экрана не первого стека; по умолчанию — на первый стек
 * @param transitions переход, с которым контейнер открывается, закрывается и ведётся жестом «назад» — целиком, вместе
 * с оболочкой, на любом шаге; `null` — переход хоста. Экраны внутри контейнера открываются со своими переходами
 * @param contentConsumer рисует оболочку; получает маршрут контейнера и область со стеками
 * @return фабрика для [Screens]
 */
public inline fun <reified R : Route> container(
    noinline stacksFunction: (R) -> List<Route>,
    stackBack: StackBack = StackBack.ToStart,
    transitions: StrataTransitions? = null,
    noinline contentConsumer: @Composable (R, ContainerScope) -> Unit,
): ScreenFactory<R> {
    return LambdaContainerFactory(
        routeClass = R::class,
        routeSerializer = serializer<R>(),
        resultType = null,
        transitions = transitions,
        stackBack = stackBack,
        stacksFunction = stacksFunction,
        contentConsumer = contentConsumer,
    )
}

// JvmName: сигнатура на JVM та же, что у container<R>, — тип результата лишь параметр типа. У форм с одним стеком она
// тоже совпала бы: тип результата лямбды на JVM стирается.

/**
 * Описывает контейнер с несколькими стеками, который возвращает результат при закрытии.
 *
 * ### Когда
 * Контейнер отдаёт итог экрану, который его открыл. Контейнер без результата — `container<R>`.
 *
 * ### Пример
 * ```
 * container<FilterRoute, FilterResult>(
 *     stacksFunction = { route -> listOf(CategoryRoute(category = route.category), PriceRoute) },
 * ) { _, scope -> FilterShell(scope) }
 * ```
 *
 * @param R маршрут контейнера; он же объявляет тип результата
 * @param O тип результата; должен совпадать с типом в маршруте, иначе код не скомпилируется
 * @param stacksFunction по маршруту контейнера возвращает маршруты первых экранов, по одному на стек; первый стек —
 * стартовый
 * @param stackBack куда ведёт «назад» с первого экрана не первого стека; по умолчанию — на первый стек
 * @param transitions переход, с которым контейнер открывается, закрывается и ведётся жестом «назад» — целиком, вместе
 * с оболочкой, на любом шаге; `null` — переход хоста. Экраны внутри контейнера открываются со своими переходами
 * @param contentConsumer рисует оболочку; получает маршрут контейнера и область со стеками
 * @return фабрика для [Screens]
 */
@JvmName("containerWithResult")
public inline fun <reified R : ResultRoute<O>, reified O : NavigationResult> container(
    noinline stacksFunction: (R) -> List<Route>,
    stackBack: StackBack = StackBack.ToStart,
    transitions: StrataTransitions? = null,
    noinline contentConsumer: @Composable (R, ContainerScope) -> Unit,
): ScreenFactory<R> {
    return LambdaContainerFactory(
        routeClass = R::class,
        routeSerializer = serializer<R>(),
        resultType = ResultType.of<O>(),
        transitions = transitions,
        stackBack = stackBack,
        stacksFunction = stacksFunction,
        contentConsumer = contentConsumer,
    )
}

/**
 * Описывает контейнер с одним стеком.
 *
 * ### Когда
 * Мастер из нескольких шагов или экран с общим заголовком: стек внутри один, и переключать нечего.
 *
 * ### Пример
 * ```
 * container<FilterWizardRoute>(startRouteFunction = { _ -> CategoryStepRoute }) { _, scope -> scope.Content() }
 * ```
 *
 * @param R маршрут контейнера
 * @param startRouteFunction по маршруту контейнера возвращает маршрут первого экрана
 * @param transitions переход, с которым контейнер открывается, закрывается и ведётся жестом «назад» — целиком, вместе
 * с оболочкой, на любом шаге; `null` — переход хоста. Экраны внутри контейнера открываются со своими переходами
 * @param contentConsumer рисует оболочку; получает маршрут контейнера и область со стеком
 * @return фабрика для [Screens]
 */
@JvmName("singleStackContainer")
public inline fun <reified R : Route> container(
    noinline startRouteFunction: (R) -> Route,
    transitions: StrataTransitions? = null,
    noinline contentConsumer: @Composable (R, ContainerScope) -> Unit,
): ScreenFactory<R> {
    return container<R>(
        stacksFunction = { route -> listOf(startRouteFunction(route)) },
        transitions = transitions,
        contentConsumer = contentConsumer,
    )
}

/**
 * Описывает контейнер с одним стеком, который возвращает результат при закрытии.
 *
 * ### Когда
 * Мастер из нескольких шагов отдаёт итог экрану, который его открыл.
 *
 * ### Пример
 * ```
 * container<FilterWizardRoute, FilterResult>(
 *     startRouteFunction = { route -> CategoryStepRoute(category = route.category) },
 * ) { _, scope -> scope.Content() }
 * ```
 *
 * @param R маршрут контейнера; он же объявляет тип результата
 * @param O тип результата; должен совпадать с типом в маршруте, иначе код не скомпилируется
 * @param startRouteFunction по маршруту контейнера возвращает маршрут первого экрана
 * @param transitions переход, с которым контейнер открывается, закрывается и ведётся жестом «назад» — целиком, вместе
 * с оболочкой, на любом шаге; `null` — переход хоста. Экраны внутри контейнера открываются со своими переходами
 * @param contentConsumer рисует оболочку; получает маршрут контейнера и область со стеком
 * @return фабрика для [Screens]
 */
@JvmName("singleStackContainerWithResult")
public inline fun <reified R : ResultRoute<O>, reified O : NavigationResult> container(
    noinline startRouteFunction: (R) -> Route,
    transitions: StrataTransitions? = null,
    noinline contentConsumer: @Composable (R, ContainerScope) -> Unit,
): ScreenFactory<R> {
    return container<R, O>(
        stacksFunction = { route -> listOf(startRouteFunction(route)) },
        transitions = transitions,
        contentConsumer = contentConsumer,
    )
}
