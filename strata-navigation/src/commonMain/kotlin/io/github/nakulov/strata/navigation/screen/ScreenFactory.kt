package io.github.nakulov.strata.navigation.screen

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.KSerializer
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlin.reflect.KClass

/**
 * Экран в реестре [Screens]: класс маршрута и его сериализатор (дерево переживает убийство процесса), вид показа и
 * объявленный результат. Простой экран — сборщик `screen<R> { route -> … }`; наследник — когда фабрике нужны
 * зависимости в конструкторе.
 */
public abstract class ScreenFactory<R : Route>(
    public val routeClass: KClass<R>,
    public val routeSerializer: KSerializer<R>,
    public val presentation: Presentation = FullScreenPresentation,
    public val resultType: ResultType<*>? = null,
) {

    // Вкладки задаёт регистрация контейнера от его маршрута; обычный экран — не контейнер.
    internal open fun findTabs(route: R): List<Route>? {
        return null
    }

    @Composable
    public abstract fun Content(route: R)

    @Composable
    internal fun RouteContent(route: Route) {
        // Хост берёт фабрику по классу маршрута (Screens.requireFactory) — приведение к R проверено реестром;
        // подавление согласовано планом #5 (KT-DOC-7).
        @Suppress("UNCHECKED_CAST")
        Content(route as R)
    }

    internal fun findRouteTabs(route: Route): List<Route>? {
        // Как в RouteContent: фабрика взята по классу маршрута (Screens.requireFactory) — приведение к R проверено
        // реестром; подавление согласовано планом #68 (KT-DOC-7).
        @Suppress("UNCHECKED_CAST")
        return findTabs(route as R)
    }

    internal fun registerRoute(builder: PolymorphicModuleBuilder<Route>) {
        builder.subclass(routeClass, routeSerializer)
    }
}
