package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.Route
import kotlin.reflect.KClass

/**
 * Команда навигации: описывает, как изменить стек экранов.
 *
 * ### Когда
 * Экран отправляет команду через `Navigator.execute`, приложение — через `NavigationHolder.execute`.
 *
 * ### Как работает
 * Команда экрана применяется к стеку, в котором он лежит. [OnParent], [OnChild] и [OnRoot] направляют её в другой стек.
 * Обычная команда принимается, только пока экран на вершине своего стека. [OnSelf] и [OnTop] принимаются и от экрана
 * под другими экранами.
 *
 * ### Пример
 * ```
 * navigator.execute(NavigationCommand.Push(route = FoundItemRoute(id = 7)))
 * navigator.execute(NavigationCommand.Pop(result = FilterResult(category)))
 * ```
 */
public sealed interface NavigationCommand {

    /**
     * Команда, которой нужен только стек, а не экран-источник. Только такие команды принимают обёртки, например
     * [OnRoot], и `NavigationHolder.execute`.
     */
    public sealed interface StackCommand : NavigationCommand

    /**
     * Открывает экран поверх текущего.
     *
     * @property route маршрут экрана
     * @property ifExists что делать, если равный маршрут уже в стеке; по умолчанию открывается ещё один экран
     */
    public data class Push(
        public val route: Route,
        public val ifExists: IfExists = IfExists.Add,
    ) : StackCommand

    /**
     * Закрывает верхний экран. Не выполняется, если он в стеке один.
     *
     * Результат, который маршрут экрана не объявил, — ошибка [IllegalStateException].
     *
     * @property result результат для экрана под закрытым или для открывшего через [OnTop]; `null` — результата нет
     */
    public data class Pop(
        public val result: NavigationResult? = null,
    ) : StackCommand

    /**
     * Заменяет верхний экран новым. У нового своя ViewModel. Чужую Activity (`activity<R, O>`) открывает только `Push`.
     * С её маршрутом `Replace` — ошибка [IllegalStateException] при выполнении.
     *
     * @property route маршрут нового экрана
     */
    public data class Replace(
        public val route: Route,
    ) : StackCommand

    /**
     * Возвращается к экрану нужного класса, закрывая всё над ним. Если таких экранов несколько, берётся ближайший к
     * вершине. Не выполняется, если такого экрана нет или закрылся бы весь стек.
     *
     * @property routeClass класс маршрута, к которому вернуться
     * @property isInclusive `true` — закрыть и сам найденный экран; по умолчанию он остаётся
     * @property result результат для экрана, который станет верхним; `null` — результата нет. Если закрывать нечего,
     * результат не доставляется, в лог пишется предупреждение
     */
    public data class PopTo(
        public val routeClass: KClass<out Route>,
        public val isInclusive: Boolean = false,
        public val result: NavigationResult? = null,
    ) : StackCommand

    /**
     * Заменяет весь стек новыми экранами. Пустой список — ошибка [IllegalArgumentException] при выполнении. Чужую
     * Activity (`activity<R, O>`) открывает только `Push`. Её маршрут в списке — ошибка [IllegalStateException].
     *
     * @property routes маршруты снизу вверх, хотя бы один
     */
    public data class NewStack(
        public val routes: List<Route>,
    ) : StackCommand

    /**
     * Выполняет несколько команд как одну. Если один шаг отклонён, стек не меняется совсем.
     *
     * ### Как работает
     * Все шаги применяются к одному и тому же стеку, даже если один из них закрыл экран-источник.
     *
     * @property commands команды по порядку
     */
    public data class Sequence(
        public val commands: List<StackCommand>,
    ) : StackCommand

    /**
     * Применяет команду уровнем выше: к стеку, где лежит контейнер этого стека. В корневом стеке — ошибка
     * [IllegalStateException].
     *
     * @property command команда для стека уровнем выше
     */
    public data class OnParent(
        public val command: StackCommand,
    ) : StackCommand

    /**
     * Применяет команду к корневому стеку. Так открывают экран на всё окно, поверх контейнера.
     *
     * @property command команда для корневого стека
     */
    public data class OnRoot(
        public val command: StackCommand,
    ) : StackCommand

    /**
     * Применяет команду к активному стеку контейнера, который лежит на вершине стека. Если на вершине не контейнер —
     * ошибка [IllegalStateException].
     *
     * ### Пример
     * ```
     * NavigationCommand.Sequence(
     *     commands = listOf(
     *         NavigationCommand.SelectStack(stack = SearchRoute),
     *         NavigationCommand.OnChild(NavigationCommand.Push(route = FoundItemRoute(id = 7))),
     *     ),
     * )
     * ```
     *
     * @property command команда для активного стека контейнера
     */
    public data class OnChild(
        public val command: StackCommand,
    ) : StackCommand

    /**
     * Показывает стек контейнера, который лежит на вершине стека. Если этот стек уже показан, закрывает в нём всё до
     * первого экрана.
     *
     * На вершине не контейнер — ошибка [IllegalStateException]. Стека нет в контейнере — ошибка
     * [IllegalArgumentException].
     *
     * @property stack маршрут, с которым стек создан при открытии контейнера. Он прежний, даже если первый экран
     * стека заменён командой [Replace]
     */
    public data class SelectStack(
        public val stack: Route,
    ) : StackCommand

    /**
     * Закрывает всё над экраном-источником и выполняет команду в его стеке.
     *
     * ### Когда
     * Список и открытый элемент стоят рядом, и нажатие в списке меняет элемент.
     *
     * ### Как работает
     * Внутри сразу [Push] с [IfExists.PopTo] или [IfExists.MoveToTop] — уже открытый равный экран остаётся со своей
     * ViewModel. Не выполняется, если источник уже закрыт, его стек закрыт экраном другого стека или отклонена
     * [command].
     *
     * ### Пример
     * ```
     * NavigationCommand.OnSelf(
     *     command = NavigationCommand.Push(route = FoundItemRoute(id = 8), ifExists = IfExists.PopTo),
     * )
     * ```
     *
     * @property command команда, которая выполнится в стеке источника
     */
    public data class OnSelf(
        public val command: StackCommand,
    ) : NavigationCommand

    /**
     * Открывает экран поверх всего, ничего не закрывая над экраном-источником.
     *
     * ### Когда
     * Список и открытый элемент стоят рядом, и список открывает фильтр, не закрывая элемент.
     *
     * ### Как работает
     * Результат открытого экрана получает источник, в каком бы стеке он ни лежал. Если источник к тому времени закрыт,
     * результат не доставляется, в лог пишется предупреждение. [IfExists] ищет равный экран только над источником.
     *
     * Не выполняется, если источник уже закрыт, его стек закрыт экраном другого стека или источник уже открыл так
     * другой экран и тот ещё не закрыт.
     *
     * ### Пример
     * ```
     * NavigationCommand.OnTop(push = NavigationCommand.Push(route = FilterRoute))
     * ```
     *
     * @property push какой экран открыть
     * @property stack в каком стеке открыть; по умолчанию — в стеке источника
     */
    public data class OnTop(
        public val push: Push,
        public val stack: TargetStack = TargetStack.Self,
    ) : NavigationCommand
}
