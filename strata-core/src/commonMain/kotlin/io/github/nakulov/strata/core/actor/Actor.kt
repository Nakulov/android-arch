package io.github.nakulov.strata.core.actor

import io.github.nakulov.strata.core.action.Action
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlin.reflect.KClass

private typealias HandlerRunnerFunction<ACTION, STATE, EFFECT> =
    (CoroutineScope, (EFFECT) -> Unit) -> HandlerRunner<ACTION, *, STATE, EFFECT>

/**
 * Actor фичи: по действию запускает его обработчик и отдаёт поток Effect. Обработчики регистрируются в `init`
 * наследника — лямбдой [on] или классом [Handler] через [handle]; маршрут — по точному классу действия.
 * Второй обработчик на тот же тип — [IllegalArgumentException] при создании, действие без обработчика —
 * [IllegalStateException] при получении.
 */
// abstract — чтобы у каждого Actor был свой именованный тип: DI и debug-сообщения различают Actor фич.
@Suppress("AbstractClassCanBeConcreteClass")
public abstract class Actor<ACTION : Action, STATE, EFFECT : Any> {

    private val runnerFunctions = mutableMapOf<KClass<out ACTION>, HandlerRunnerFunction<ACTION, STATE, EFFECT>>()

    protected inline fun <reified A : ACTION> on(
        strategy: Strategy,
        noinline errorFunction: (Throwable) -> EFFECT?,
        noinline handleFunction: (A, STATE) -> Flow<EFFECT>,
    ) {
        val handler = createLambdaHandler(
            strategy,
            errorFunction,
            handleFunction,
        )
        register(A::class, handler) { action -> action as A }
    }

    protected inline fun <reified A : ACTION> handle(handler: Handler<A, STATE, EFFECT>) {
        register(A::class, handler) { action -> action as A }
    }

    @PublishedApi
    internal fun <A : ACTION> register(
        actionClass: KClass<A>,
        handler: Handler<A, STATE, EFFECT>,
        castFunction: (ACTION) -> A,
    ) {
        require(actionClass !in runnerFunctions) { "Второй обработчик для ${actionClass.simpleName}" }
        runnerFunctions[actionClass] = { scope, effectConsumer ->
            HandlerRunner(
                handler = handler,
                castFunction = castFunction,
                scope = scope,
                effectConsumer = effectConsumer,
            )
        }
    }

    @PublishedApi
    internal fun <A : ACTION> createLambdaHandler(
        strategy: Strategy,
        errorFunction: (Throwable) -> EFFECT?,
        handleFunction: (A, STATE) -> Flow<EFFECT>,
    ): Handler<A, STATE, EFFECT> {
        return object : Handler<A, STATE, EFFECT>(strategy) {

            override fun handle(action: A, state: STATE): Flow<EFFECT> {
                return handleFunction(action, state)
            }

            override fun onError(action: A, error: Throwable): EFFECT? {
                return errorFunction(error)
            }
        }
    }

    internal fun createActionConsumer(
        scope: CoroutineScope,
        effectConsumer: (EFFECT) -> Unit,
    ): (ACTION, STATE) -> Unit {
        val runners = runnerFunctions.mapValues { (_, runnerFunction) -> runnerFunction(scope, effectConsumer) }
        return { action, state ->
            val runner = checkNotNull(runners[action::class]) { "Нет обработчика для ${action::class.simpleName}" }
            runner.run(action, state)
        }
    }
}
