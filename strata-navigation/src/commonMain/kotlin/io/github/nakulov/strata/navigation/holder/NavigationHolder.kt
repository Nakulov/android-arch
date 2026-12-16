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
import io.github.nakulov.strata.navigation.tree.StackAddress
import io.github.nakulov.strata.navigation.tree.StackTarget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Держатель дерева навигации Activity или окна: [state] — дерево только на чтение, [execute] — команда приложения
 * корневому стеку (ссылка, уведомление), [back] — «назад» по активному пути. Создаётся `navigationHolder(owner, …)`
 * или `rememberNavigationHolder(…)`, рисует его `StrataNavHost`; экран получает `Navigator` своей записи.
 */
public class NavigationHolder internal constructor(
    internal val screens: Screens,
    initialState: NavigationState,
    private val commandReducer: CommandReducer,
    private val backReducer: BackReducer,
    private val codec: NavigationStateCodec,
    private val logger: StrataNavigationLogger,
) {

    /** Дерево навигации; меняется только командами. */
    public val state: StateFlow<NavigationState>

    private val mutableState = MutableStateFlow(initialState)

    // state объявлен выше приватного поля (KT-CLASS-5), а строится из него — присваивается после инициализации.
    init {
        state = mutableState.asStateFlow()
    }

    /** Команда приложения корневому стеку: ссылка, уведомление, сброс стека после выхода из аккаунта. */
    public fun execute(command: NavigationCommand.StackCommand): CommandResult {
        return update { current ->
            commandReducer.reduceAt(StackTarget(state = current, address = StackAddress.Root), command)
        }
    }

    /**
     * «Назад» по активному пути: снимает верхнюю запись или возвращает на стартовую вкладку. Вызов идёт мимо
     * диспетчера `navigationevent`: обработчики поверх экрана — обычный Compose `Dialog`, свой
     * `NavigationBackHandler` — его не получают, и пользователь уходит с экрана вместо закрытия диалога. «Назад» от
     * пользователя — клавишу, кнопку мыши — приложение отправляет в диспетчер своим `NavigationEventInput`, а не
     * вызовом `back()`.
     */
    public fun back(): CommandResult {
        return update { current -> backReducer.back(current) }
    }

    // Хост спрашивает на каждой рекомпозиции: дерево не меняется, отказ не пишется в лог.
    internal fun canGoBack(state: NavigationState): Boolean {
        return backReducer.back(state) is Reduction.Applied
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
