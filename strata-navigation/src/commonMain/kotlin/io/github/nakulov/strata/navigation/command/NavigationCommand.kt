package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.Route
import kotlin.reflect.KClass

/**
 * Команда навигации — данные без логики: Router отдаёт её `Navigator.execute`, тест Router сравнивает команды через
 * `equals`. Применяется к стеку записи, от которой пришла; [OnParent] и [OnRoot] — к стеку выше и к корню,
 * [OnChild] — к активному стеку контейнера на вершине.
 */
public sealed interface NavigationCommand {

    /** Открывает [route]; [ifExists] — что делать, если равный маршрут уже в стеке (ближайший сверху). */
    public data class Push(
        public val route: Route,
        public val ifExists: IfExists = IfExists.Add,
    ) : NavigationCommand

    /** Снимает верхнюю запись; [result] получает запись, ставшая верхней. В стеке одна запись — не выполнено. */
    public data class Pop(
        public val result: NavigationResult? = null,
    ) : NavigationCommand

    /** Заменяет верхнюю запись новой — со своим id и ViewModel. */
    public data class Replace(
        public val route: Route,
    ) : NavigationCommand

    /**
     * Снимает записи над ближайшей сверху записью класса [routeClass], [isInclusive] — и её; [result] получает
     * запись, ставшая верхней. Записи этого класса нет — не выполнено.
     */
    public data class PopTo(
        public val routeClass: KClass<out Route>,
        public val isInclusive: Boolean = false,
        public val result: NavigationResult? = null,
    ) : NavigationCommand

    /** Заменяет весь стек записями [routes], не пустой. */
    public data class NewStack(
        public val routes: List<Route>,
    ) : NavigationCommand

    /** Применяет [commands] по очереди как одну: шаг не выполнен — дерево не меняется. */
    public data class Sequence(
        public val commands: List<NavigationCommand>,
    ) : NavigationCommand

    /** [command] — стеку, где лежит контейнер этого стека; в корне — ошибка. */
    public data class OnParent(
        public val command: NavigationCommand,
    ) : NavigationCommand

    /** [command] — корневому стеку. */
    public data class OnRoot(
        public val command: NavigationCommand,
    ) : NavigationCommand

    /**
     * [command] — активному стеку контейнера на вершине стека: Router мастера кладёт шаг `OnChild(Push(step))`.
     * Адрес — от дерева на этом шаге `Sequence`: после `SelectTab` — выбранная вкладка. Не контейнер — ошибка.
     */
    public data class OnChild(
        public val command: NavigationCommand,
    ) : NavigationCommand

    /** Показывает вкладку [tab] контейнера на вершине стека; повтор активной — снимает её стек до корня. */
    public data class SelectTab(
        public val tab: Route,
    ) : NavigationCommand
}
