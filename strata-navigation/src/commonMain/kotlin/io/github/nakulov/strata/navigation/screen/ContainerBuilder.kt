package io.github.nakulov.strata.navigation.screen

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.serializer
import kotlin.jvm.JvmName

/**
 * Описывает контейнер: экран со вкладками, у каждой из которых свой стек.
 *
 * ### Когда
 * Нужны вкладки с общей панелью или мастер из нескольких шагов.
 *
 * ### Как работает
 * Контейнер рисует только оболочку, то есть панель вкладок и общий заголовок. Экран вкладки появляется там,
 * где оболочка вызвала `scope.Content()`. Контейнер всегда занимает всё окно.
 *
 * Пустой список вкладок или повтор в нём — ошибка [IllegalArgumentException] при открытии контейнера.
 *
 * ### Пример
 * ```
 * container<HomeRoute>(
 *     tabsFunction = { _ -> listOf(SearchRoute, FavoritesRoute) },
 * ) { _, scope -> HomeShell(scope) }
 * ```
 *
 * @param R маршрут контейнера
 * @param tabsFunction по маршруту контейнера возвращает маршруты вкладок; первая — стартовая
 * @param transitions переход, с которым контейнер открывается, закрывается и ведётся жестом «назад» — целиком, вместе
 * с оболочкой, на любом шаге; `null` — переход хоста. Экраны внутри контейнера открываются со своими переходами
 * @param contentConsumer рисует оболочку; получает маршрут контейнера и область с вкладками
 * @return фабрика для [Screens]
 */
public inline fun <reified R : Route> container(
    noinline tabsFunction: (R) -> List<Route>,
    transitions: StrataTransitions? = null,
    noinline contentConsumer: @Composable (R, ContainerScope) -> Unit,
): ScreenFactory<R> {
    return LambdaContainerFactory(
        routeClass = R::class,
        routeSerializer = serializer<R>(),
        resultType = null,
        transitions = transitions,
        tabsFunction = tabsFunction,
        contentConsumer = contentConsumer,
    )
}

// JvmName: сигнатура на JVM та же, что у container<R>, — тип результата лишь параметр типа.

/**
 * Описывает контейнер, который возвращает результат при закрытии.
 *
 * ### Когда
 * Мастер из нескольких шагов отдаёт итог экрану, который его открыл. Контейнер без результата — `container<R>`.
 *
 * ### Пример
 * ```
 * container<FilterWizardRoute, FilterResult>(
 *     tabsFunction = { route -> listOf(CategoryStepRoute(route.category)) },
 * ) { _, scope -> scope.Content() }
 * ```
 *
 * @param R маршрут контейнера; он же объявляет тип результата
 * @param O тип результата; должен совпадать с типом в маршруте, иначе код не скомпилируется
 * @param tabsFunction по маршруту контейнера возвращает маршруты вкладок; первая — стартовая
 * @param transitions переход, с которым контейнер открывается, закрывается и ведётся жестом «назад» — целиком, вместе
 * с оболочкой, на любом шаге; `null` — переход хоста. Экраны внутри контейнера открываются со своими переходами
 * @param contentConsumer рисует оболочку; получает маршрут контейнера и область с вкладками
 * @return фабрика для [Screens]
 */
@JvmName("containerWithResult")
public inline fun <reified R : ResultRoute<O>, reified O : NavigationResult> container(
    noinline tabsFunction: (R) -> List<Route>,
    transitions: StrataTransitions? = null,
    noinline contentConsumer: @Composable (R, ContainerScope) -> Unit,
): ScreenFactory<R> {
    return LambdaContainerFactory(
        routeClass = R::class,
        routeSerializer = serializer<R>(),
        resultType = ResultType.of<O>(),
        transitions = transitions,
        tabsFunction = tabsFunction,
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
 * container<FilterWizardRoute>(
 *     startRouteFunction = { _ -> CategoryStepRoute },
 * ) { _, scope -> scope.Content() }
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
        tabsFunction = { route -> listOf(startRouteFunction(route)) },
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
 *     startRouteFunction = { route -> CategoryStepRoute(route.category) },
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
        tabsFunction = { route -> listOf(startRouteFunction(route)) },
        transitions = transitions,
        contentConsumer = contentConsumer,
    )
}
