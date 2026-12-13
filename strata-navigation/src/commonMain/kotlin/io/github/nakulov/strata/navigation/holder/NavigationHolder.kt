package io.github.nakulov.strata.navigation.holder

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.StrataNavigationLogger
import io.github.nakulov.strata.navigation.UuidSupplier
import io.github.nakulov.strata.navigation.command.BackReducer
import io.github.nakulov.strata.navigation.command.CommandReducer
import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.command.EntryFactory
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.command.PopReducer
import io.github.nakulov.strata.navigation.command.PushReducer
import io.github.nakulov.strata.navigation.command.Reduction
import io.github.nakulov.strata.navigation.command.TabReducer
import io.github.nakulov.strata.navigation.createPlatformLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.NavigationStateCodec
import io.github.nakulov.strata.navigation.tree.StackAddress
import io.github.nakulov.strata.navigation.tree.StackTarget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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

    internal companion object {

        fun create(
            screens: Screens,
            start: Route,
            savedText: String?,
            logger: StrataNavigationLogger = createPlatformLogger(),
            idSupplier: () -> String = UuidSupplier(),
        ): NavigationHolder {
            val entryFactory = EntryFactory(screens, idSupplier)
            val popReducer = PopReducer(screens)
            val codec = NavigationStateCodec(screens.serializersModule)
            val initialState = savedText?.let { text -> codec.decode(text) }
                ?: NavigationState(root = listOf(entryFactory.createEntry(start)))
            return NavigationHolder(
                screens = screens,
                initialState = initialState,
                commandReducer = CommandReducer(
                    pushReducer = PushReducer(entryFactory),
                    popReducer = popReducer,
                    tabReducer = TabReducer(),
                ),
                backReducer = BackReducer(popReducer),
                codec = codec,
                logger = logger,
            )
        }
    }

    /** Дерево навигации; меняется только командами. */
    public val state: StateFlow<NavigationState>

    private val mutableState = MutableStateFlow(initialState)

    // state объявлен выше приватного поля (KT-CLASS-5), а строится из него — присваивается после инициализации.
    init {
        state = mutableState.asStateFlow()
    }

    /** Команда приложения корневому стеку: ссылка, уведомление, сброс стека после выхода из аккаунта. */
    public fun execute(command: NavigationCommand): CommandResult {
        return update { current ->
            commandReducer.reduceAt(StackTarget(state = current, address = StackAddress.Root), command)
        }
    }

    /** «Назад» по активному пути: снимает верхнюю запись или возвращает на стартовую вкладку. */
    public fun back(): CommandResult {
        return update { current -> backReducer.back(current) }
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
        return NavigationResultReceiver { takeResult(entryId) }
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
                reduction.warnings.forEach { warning -> logger.warn(warning) }
                CommandResult.Executed
            }

            is Reduction.Rejected -> {
                logger.warn(reduction.warning)
                CommandResult.NotExecuted
            }
        }
    }
}
