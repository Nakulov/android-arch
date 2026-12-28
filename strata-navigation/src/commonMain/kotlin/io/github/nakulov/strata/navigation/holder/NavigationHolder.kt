package io.github.nakulov.strata.navigation.holder

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.command.BackReducer
import io.github.nakulov.strata.navigation.command.CommandReducer
import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.command.Reduction
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.NavigationStateCodec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Хранит стек экранов Activity или окна и применяет к нему команды.
 *
 * ### Когда
 * Держатель один на Activity или окно. В композиции его создаёт `rememberNavigationHolder`, вне её —
 * [navigationHolder]. Рисует его `StrataNavHost`. Экран с держателем не работает, у него есть свой [Navigator].
 *
 * ### Как работает
 * Держатель переживает поворот, а стек — ещё и убийство процесса. Команды можно отправлять с любого потока.
 *
 * ### Пример
 * ```
 * val holder = navigationHolder(owner = activity, screens = screens, start = SearchRoute)
 * holder.execute(NavigationCommand.Push(route = FoundItemRoute(id = 7)))
 * ```
 */
public class NavigationHolder internal constructor(
    internal val screens: Screens,
    initialState: NavigationState,
    private val commandReducer: CommandReducer,
    private val backReducer: BackReducer,
    private val codec: NavigationStateCodec,
    private val logger: StrataNavigationLogger,
) {

    /**
     * Все открытые экраны. Меняется после каждой выполненной команды и когда экран забрал результат.
     */
    public val state: StateFlow<NavigationState>

    private val mutableState = MutableStateFlow(initialState)

    // state объявлен выше приватного поля (KT-CLASS-5), а строится из него — присваивается после инициализации.
    init {
        state = mutableState.asStateFlow()
    }

    /**
     * Выполняет команду приложения в корневом стеке: открыть экран по ссылке или уведомлению, сбросить стек после
     * выхода из аккаунта.
     *
     * ### Как работает
     * Результат нового экрана, открытого командой `Push`, получает не экран под ним, а владелец держателя — Activity
     * или окно. Они забирают его через [createHostResultReceiver].
     *
     * @param command команда; [NavigationCommand.OnSelf] и [NavigationCommand.OnTop] не подходят, им нужен
     * экран-источник
     * @return выполнена ли команда
     * @throws IllegalStateException если команде не подходит стек: например, `SelectStack`, когда на вершине не
     * контейнер. Или `Replace` либо `NewStack` открывают чужую Activity
     * @throws IllegalArgumentException если `NewStack` пуст или стека нет в контейнере
     */
    public fun execute(command: NavigationCommand.StackCommand): CommandResult {
        return update { current -> commandReducer.reduceFromHost(current, command) }
    }

    /**
     * Возвращается на шаг назад: закрывает верхний экран. С первого экрана не первого стека контейнера — туда, куда
     * ведёт `StackBack` этого контейнера.
     *
     * ### Когда
     * «Назад» решило само приложение. Нажатие клавиши или кнопки мыши сюда не передают: вызов идёт мимо обработчиков
     * поверх экрана, например диалога Compose, и вместо диалога закроется экран. Нажатие отправляют в диспетчер
     * `navigationevent` своим `NavigationEventInput`.
     *
     * @return [CommandResult.NotExecuted], если возвращаться некуда
     */
    public fun back(): CommandResult {
        return update { current -> backReducer.back(current) }
    }

    /**
     * Создаёт приёмник результата экранов, открытых командой `Push` в [execute].
     *
     * ### Когда
     * Activity или окну нужен результат такого экрана. `StrataActivity` из `strata-screen` забирает его сама.
     *
     * @return приёмник; незабранный результат в нём переживает поворот и убийство процесса
     */
    public fun createHostResultReceiver(): NavigationResultReceiver {
        return object : NavigationResultReceiver {

            override val hasPendingResult: Flow<Boolean> = state.map { current -> current.hostResult != null }
                .distinctUntilChanged()

            override fun takeResult(): NavigationResult? {
                return this@NavigationHolder.takeHostResult()
            }
        }
    }

    // Жест Nav3 показывает предыдущую видимую запись. true — «назад» откроет другую, и показывать её нельзя. Хост
    // спрашивает на каждой рекомпозиции: дерево не меняется, отказ не пишется в лог.
    internal fun isBackWithoutPreview(state: NavigationState): Boolean {
        val stateAfterBack = findStateAfterBack(state) ?: return false
        val previewIds = state.getVisibleEntries()
            .dropLast(n = 1)
            .map { entry -> entry.id }
        val idsAfterBack = stateAfterBack.getVisibleEntries()
            .map { entry -> entry.id }
        return idsAfterBack != previewIds
    }

    // Каким станет дерево, если жест «назад» завершат; null — возвращаться некуда.
    internal fun findStateAfterBack(state: NavigationState): NavigationState? {
        return when (val reduction = backReducer.back(state)) {
            is Reduction.Applied -> reduction.state
            is Reduction.Rejected -> null
        }
    }

    internal fun createNavigator(entryId: String): Navigator {
        return Navigator { command ->
            update { current ->
                commandReducer.reduceFrom(
                    current,
                    entryId,
                    command,
                )
            }
        }
    }

    internal fun createResultReceiver(entryId: String): NavigationResultReceiver {
        return object : NavigationResultReceiver {

            override val hasPendingResult: Flow<Boolean> = state.map { current ->
                current.findEntry(entryId)
                    ?.result != null
            }
                .distinctUntilChanged()

            override fun takeResult(): NavigationResult? {
                return this@NavigationHolder.takeResult(entryId)
            }
        }
    }

    // Закрывает запись, где бы она ни была в стеке: так отвечает чужая Activity; null — результата у неё нет. Отказ
    // пишется в лог, как у команды.
    internal fun createEntryCloseConsumer(entryId: String): (NavigationResult?) -> Unit {
        return { result ->
            update { current ->
                commandReducer.closeEntry(
                    current,
                    entryId,
                    result,
                )
            }
        }
    }

    internal fun encodeState(state: NavigationState): String {
        return codec.encode(state)
    }

    private fun takeResult(entryId: String): NavigationResult? {
        var result: NavigationResult? = null
        mutableState.update { current ->
            val taken = current.findEntry(entryId)
                ?.result
            result = taken
            if (taken == null) current else clearResult(current, entryId)
        }
        return result
    }

    private fun takeHostResult(): NavigationResult? {
        var result: NavigationResult? = null
        mutableState.update { current ->
            val taken = current.hostResult
            result = taken
            if (taken == null) {
                current
            } else {
                current.copy(hostResult = null)
            }
        }
        return result
    }

    private fun clearResult(state: NavigationState, entryId: String): NavigationState {
        return state.withEntry(entryId) { entry -> entry.copy(result = null) }
    }

    // Чистая функция допускает повтор: при гонке update применяет команду заново к новому дереву.
    private fun update(reductionFunction: (NavigationState) -> Reduction): CommandResult {
        lateinit var reduction: Reduction
        mutableState.update { current ->
            val reduced = reductionFunction(current)
            reduction = reduced
            when (reduced) {
                is Reduction.Applied -> reduced.state
                is Reduction.Rejected -> current
            }
        }
        return publish(reduction)
    }

    private fun publish(reduction: Reduction): CommandResult {
        return when (reduction) {
            is Reduction.Applied -> {
                val warnings = reduction.warnings
                warnings.forEach { warning -> logger.warn(warning) }
                CommandResult.Executed
            }

            is Reduction.Rejected -> {
                logger.warn(reduction.warning)
                CommandResult.NotExecuted
            }
        }
    }
}
