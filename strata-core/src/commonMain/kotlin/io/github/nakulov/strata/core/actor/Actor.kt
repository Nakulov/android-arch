package io.github.nakulov.strata.core.actor

import io.github.nakulov.strata.core.action.Action
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlin.reflect.KClass

private typealias HandlerRunnerFunction<ACTION, STATE, EFFECT> =
    (CoroutineScope, (EFFECT) -> Unit) -> HandlerRunner<ACTION, *, STATE, EFFECT>

/**
 * Базовый класс обработки действий: по действию запускает его обработчик, обработчик отдаёт поток Effect.
 *
 * ### Когда
 * У каждой фичи свой Actor. Здесь живёт всё, что не чистая функция: запросы, таймеры, чтение базы.
 *
 * ### Как работает
 * Обработчики регистрируются в `init` наследника: лямбдой через [on] или классом через [handle]. Обработчик выбирается
 * по точному классу действия. Действие без обработчика — ошибка [IllegalStateException], она роняет приложение.
 *
 * Обработчики работают в scope фичи и не переключают поток. Поток для запросов выбирает сам обработчик, например через
 * `flowOn`.
 *
 * ### Пример
 * ```
 * class SearchActor(
 *     private val repository: SearchRepository,
 * ) : Actor<SearchAction, SearchState, SearchEffect>() {
 *
 *     init {
 *         on<SearchAction.Query>(Strategy.Latest, { error -> SearchEffect.Failed(error) }) { query, _ ->
 *             repository.search(query.text)
 *                 .map { results -> SearchEffect.Found(results) }
 *         }
 *         handle(RetryHandler(repository))
 *     }
 * }
 * ```
 *
 * @param ACTION тип действий фичи
 * @param STATE тип состояния фичи
 * @param EFFECT тип Effect фичи
 */
// abstract — чтобы у каждого Actor был свой именованный тип: DI и debug-сообщения различают Actor фич.
@Suppress("AbstractClassCanBeConcreteClass")
public abstract class Actor<ACTION : Action, STATE, EFFECT : Any> {

    private val runnerFunctions = mutableMapOf<KClass<out ACTION>, HandlerRunnerFunction<ACTION, STATE, EFFECT>>()

    /**
     * Регистрирует обработчик действия [A] лямбдой.
     *
     * ### Когда
     * Обработка умещается в несколько строк. Для большой логики есть [handle] с классом [Handler].
     *
     * ### Пример
     * ```
     * on<SearchAction.Query>(
     *     strategy = Strategy.Latest,
     *     errorFunction = { error -> SearchEffect.Failed(error) },
     * ) { query, _ ->
     *     repository.search(query.text)
     *         .map { results -> SearchEffect.Found(results) }
     * }
     * ```
     *
     * @param A точный класс действия; его наследники сюда не попадают
     * @param strategy что делать с новым действием, пока выполняется предыдущее
     * @param errorFunction переводит ошибку обработчика в Effect; `null` — ошибка не ожидалась, приложение падает.
     * Отмена корутины сюда не попадает
     * @param handleFunction по действию и состоянию возвращает поток Effect; состояние — на момент, когда фича взяла
     * действие из очереди
     * @throws IllegalArgumentException если обработчик для [A] уже есть
     */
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

    /**
     * Регистрирует обработчик действия [A] классом.
     *
     * @param A точный класс действия; его наследники сюда не попадают
     * @param handler обработчик со своей стратегией и обработкой ошибок
     * @throws IllegalArgumentException если обработчик для [A] уже есть
     */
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
