package io.github.nakulov.strata.navigation.screen

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.serializer

/**
 * Фабрика контейнера: [tabsFunction] — вкладки от маршрута контейнера, первая — стартовая;
 * `container<Tabs>(tabsFunction = { _ -> listOf(Feed, Profile) }) { _, scope -> TabsShell(scope) }`. Оболочку
 * вокруг экрана вкладки рисует хост, `scope.Content()` — экран активной вкладки. [result] — тип результата для
 * `Pop(result = …)`, снимающего контейнер. Контейнер — всегда полный экран.
 */
public inline fun <reified R : Route> container(
    noinline tabsFunction: (R) -> List<Route>,
    result: ResultType<*>? = null,
    noinline contentConsumer: @Composable (R, ContainerScope) -> Unit,
): ScreenFactory<R> {
    return LambdaContainerFactory(
        routeClass = R::class,
        routeSerializer = serializer<R>(),
        resultType = result,
        tabsFunction = tabsFunction,
        contentConsumer = contentConsumer,
    )
}
