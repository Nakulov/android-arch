package io.github.nakulov.strata.navigation.screen

import androidx.compose.runtime.Composable
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.KSerializer
import kotlinx.serialization.modules.PolymorphicModuleBuilder
import kotlin.reflect.KClass

/**
 * Описание экрана для [Screens]: какой маршрут его открывает, как он показан и что рисует.
 *
 * ### Когда
 * Фабрику создаёт DI, и ей нужны зависимости в конструкторе. В остальных случаях короче функция `screen`.
 *
 * ### Как работает
 * Фабрика одна на все открытия экрана, поэтому данные одного открытия в ней не хранят.
 *
 * ### Пример
 * ```
 * class FoundItemScreenFactory(
 *     private val repository: SearchRepository,
 * ) : ScreenFactory<FoundItemRoute>(FoundItemRoute::class, serializer<FoundItemRoute>()) {
 *
 *     @Composable
 *     override fun Content(route: FoundItemRoute) {
 *         FoundItemScreen(route.id, repository)
 *     }
 * }
 * ```
 *
 * @param R маршрут экрана
 * @property routeClass класс маршрута; в [Screens] он не повторяется
 * @property routeSerializer сериализатор маршрута: с ним стек переживает убийство процесса
 * @property presentation как показать экран; по умолчанию — на всё окно
 * @property resultType тип результата экрана; `null` — экран закрывается без результата
 * @property transitions переход, с которым экран открывается, закрывается и ведётся жестом «назад»; `null` —
 * переход хоста. Экрану, показанному диалогом или bottom sheet, не действует: у них своя анимация
 */
public abstract class ScreenFactory<R : Route>(
    public val routeClass: KClass<R>,
    public val routeSerializer: KSerializer<R>,
    public val presentation: Presentation = FullScreenPresentation,
    public val resultType: ResultType<*>? = null,
    public val transitions: StrataTransitions? = null,
) {

    // Читается только у контейнера; у обычного экрана и контейнера с одним стеком выбирать не из чего.
    internal open val stackBack: StackBack = StackBack.ToStart

    // Стеки задаёт регистрация контейнера от его маршрута; обычный экран — не контейнер.
    internal open fun findStacks(route: R): List<Route>? {
        return null
    }

    /**
     * Рисует экран.
     *
     * @param route маршрут, которым экран открыт
     */
    @Composable
    public abstract fun Content(route: R)

    @Composable
    internal fun RouteContent(route: Route) {
        // Хост берёт фабрику по классу маршрута (Screens.requireFactory) — приведение к R проверено реестром;
        // подавление согласовано планом #5 (KT-DOC-7).
        @Suppress("UNCHECKED_CAST")
        Content(route as R)
    }

    internal fun findRouteStacks(route: Route): List<Route>? {
        // Как в RouteContent: фабрика взята по классу маршрута (Screens.requireFactory) — приведение к R проверено
        // реестром; подавление согласовано планом #68 (KT-DOC-7).
        @Suppress("UNCHECKED_CAST")
        return findStacks(route as R)
    }

    internal fun registerRoute(builder: PolymorphicModuleBuilder<Route>) {
        builder.subclass(routeClass, routeSerializer)
    }
}
