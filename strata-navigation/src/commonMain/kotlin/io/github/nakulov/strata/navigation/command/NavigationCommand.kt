package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.Route
import kotlin.reflect.KClass

/**
 * Команда навигации — данные без логики: Router отдаёт её `Navigator.execute`, тест Router сравнивает команды через
 * `equals`. Применяется к стеку записи, от которой пришла; [OnParent] и [OnRoot] — к стеку выше и к корню,
 * [OnChild] — к активному стеку контейнера на вершине, [OnSelf] и [OnTop] — к стеку записи, даже если она не на
 * вершине.
 */
public sealed interface NavigationCommand {

    /**
     * Команда стеку: ей нужен только стек, а не запись-источник. Обёртки и `NavigationHolder.execute` принимают
     * только её: [OnSelf] и [OnTop] без источника или внутри другой команды не компилируются.
     */
    public sealed interface StackCommand : NavigationCommand

    /** Открывает [route]; [ifExists] — что делать, если равный маршрут уже в стеке (ближайший сверху). */
    public data class Push(
        public val route: Route,
        public val ifExists: IfExists = IfExists.Add,
    ) : StackCommand

    /** Снимает верхнюю запись; [result] получает запись, ставшая верхней. В стеке одна запись — не выполнено. */
    public data class Pop(
        public val result: NavigationResult? = null,
    ) : StackCommand

    /** Заменяет верхнюю запись новой — со своим id и ViewModel. */
    public data class Replace(
        public val route: Route,
    ) : StackCommand

    /**
     * Снимает записи над ближайшей сверху записью класса [routeClass], [isInclusive] — и её; [result] получает
     * запись, ставшая верхней. Записи этого класса нет — не выполнено.
     */
    public data class PopTo(
        public val routeClass: KClass<out Route>,
        public val isInclusive: Boolean = false,
        public val result: NavigationResult? = null,
    ) : StackCommand

    /** Заменяет весь стек записями [routes], не пустой. */
    public data class NewStack(
        public val routes: List<Route>,
    ) : StackCommand

    /** Применяет [commands] по очереди как одну: шаг не выполнен — дерево не меняется. */
    public data class Sequence(
        public val commands: List<StackCommand>,
    ) : StackCommand

    /** [command] — стеку, где лежит контейнер этого стека; в корне — ошибка. */
    public data class OnParent(
        public val command: StackCommand,
    ) : StackCommand

    /** [command] — корневому стеку. */
    public data class OnRoot(
        public val command: StackCommand,
    ) : StackCommand

    /**
     * [command] — активному стеку контейнера на вершине стека: Router мастера кладёт шаг `OnChild(Push(step))`.
     * Адрес — от дерева на этом шаге `Sequence`: после `SelectTab` — выбранная вкладка. Не контейнер — ошибка.
     */
    public data class OnChild(
        public val command: StackCommand,
    ) : StackCommand

    /** Показывает вкладку [tab] контейнера на вершине стека; повтор активной — снимает её стек до корня. */
    public data class SelectTab(
        public val tab: Route,
    ) : StackCommand

    /**
     * Снимает всё над записью-источником и выполняет [command] на её стеке — список рядом с деталью меняет деталь:
     * `OnSelf(Push(Item(2)))`. Если [command] — сразу [Push] с [IfExists.PopTo] или [IfExists.MoveToTop], ближайшая
     * сверху равная запись над источником остаётся со своей ViewModel. [command] не выполнена — дерево не меняется.
     * Источника нет в дереве или его стек закрыт экраном другого стека — не выполнено. Экран поверх детали, не закрывая
     * её, открывает [OnTop].
     */
    public data class OnSelf(
        public val command: StackCommand,
    ) : NavigationCommand

    /**
     * Открывает [push] в стеке [stack] от записи-источника, ничего не снимая: список рядом с деталью открывает фильтр,
     * деталь остаётся — `OnTop(Push(Filter))`. Результат открытого экрана получает источник, в каком бы стеке он ни
     * лежал; источника уже нет — результат отбрасывается с предупреждением. [IfExists] ищет равную запись только над
     * источником, в стеке выше — над его контейнером. Не выполнено: источника нет в дереве, его стек закрыт экраном
     * другого стека, открытый им экран ещё не закрыт.
     */
    public data class OnTop(
        public val push: Push,
        public val stack: TargetStack = TargetStack.Self,
    ) : NavigationCommand
}
