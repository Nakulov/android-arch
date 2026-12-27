package io.github.nakulov.strata.navigation.screen

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlin.reflect.KClass

private const val DUPLICATE_ROUTES = "Маршрут зарегистрирован в Screens дважды: "
private const val UNREGISTERED_ROUTE = "Экран не зарегистрирован в Screens: "
private const val UNDECLARED_RESULT = "Результат не объявлен на маршруте экрана — ResultRoute<…> и screen<R, O>: "

/**
 * Все экраны приложения. По этому списку навигация находит экран маршрута и сохраняет стек.
 *
 * ### Когда
 * Создаётся один раз и передаётся держателю навигации. Открыть экран, которого здесь нет, нельзя — это ошибка
 * [IllegalStateException].
 *
 * ### Как работает
 * Экран находится по точному классу маршрута. Сериализаторы маршрутов и результатов берутся из описаний экранов.
 * Поэтому стек переживает убийство процесса.
 *
 * ### Пример
 * ```
 * val screens = Screens(
 *     setOf(
 *         screen<SearchRoute> { _ -> SearchScreen() },
 *         screen<FoundItemRoute> { route -> FoundItemScreen(route.id) },
 *     ),
 * )
 * ```
 *
 * @param factories описания экранов, по одному на класс маршрута
 * @param missingMessageFunction текст ошибки для маршрута, экрана которого здесь нет; по умолчанию текст называет
 * только маршрут
 * @throws IllegalArgumentException если класс маршрута повторяется
 */
public class Screens(
    factories: Set<ScreenFactory<*>>,
    private val missingMessageFunction: ((Route) -> String)? = null,
) {

    internal val serializersModule: SerializersModule

    private val factoryByRoute: Map<KClass<out Route>, ScreenFactory<*>>

    // Поля объявлены выше init (KT-CLASS-5), а строятся из параметра после проверки повторов.
    init {
        val duplicates = factories.groupBy { factory -> factory.routeClass }
            .filterValues { sameRoute -> sameRoute.size > 1 }
            .keys
        require(duplicates.isEmpty()) {
            DUPLICATE_ROUTES + duplicates.joinToString { routeClass ->
                routeClass.simpleName
                    .orEmpty()
            }
        }
        factoryByRoute = factories.associateBy { factory -> factory.routeClass }
        serializersModule = createSerializersModule(factories)
    }

    internal fun requireFactory(route: Route): ScreenFactory<*> {
        return checkNotNull(factoryByRoute[route::class]) {
            missingMessageFunction?.invoke(route) ?: (UNREGISTERED_ROUTE + route::class.simpleName)
        }
    }

    internal fun findStacks(route: Route): List<Route>? {
        return requireFactory(route).findRouteStacks(route)
    }

    internal fun getStackBack(route: Route): StackBack {
        return requireFactory(route).stackBack
    }

    internal fun requireDeclaredResult(route: Route, result: NavigationResult) {
        val resultClass = requireFactory(route).resultType
            ?.resultClass
        check(resultClass != null && resultClass.isInstance(result)) { UNDECLARED_RESULT + route::class.simpleName }
    }

    private fun createSerializersModule(factories: Set<ScreenFactory<*>>): SerializersModule {
        return SerializersModule {
            polymorphic(Route::class) {
                factories.forEach { factory -> factory.registerRoute(this) }
            }
            polymorphic(NavigationResult::class) {
                factories.mapNotNull { factory -> factory.resultType }
                    .distinctBy { resultType -> resultType.resultClass }
                    .forEach { resultType -> resultType.registerIn(this) }
            }
        }
    }
}
