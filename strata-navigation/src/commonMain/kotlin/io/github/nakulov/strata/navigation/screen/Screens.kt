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
 * Реестр экранов: по нему держатель проверяет переходы и сохраняет дерево, хост рисует записи. Руками —
 * `Screens(setOf(screen<Home> { … }, …))`, через DI — множество фабрик. Повтор класса маршрута — ошибка при
 * создании.
 */
public class Screens(
    factories: Set<ScreenFactory<*>>,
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
        return checkNotNull(factoryByRoute[route::class]) { UNREGISTERED_ROUTE + route::class.simpleName }
    }

    internal fun findTabs(route: Route): List<Route>? {
        return requireFactory(route).findRouteTabs(route)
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
