package io.github.nakulov.strata.core

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.log.StrataCoreLogger
import io.github.nakulov.strata.core.log.createPlatformLogger
import io.github.nakulov.strata.core.news.News
import io.github.nakulov.strata.core.processor.PostProcessor
import io.github.nakulov.strata.core.processor.PreProcessor
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.core.saving.StateDecoder
import io.github.nakulov.strata.core.saving.StateEncoder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Базовый класс фичи: хранит состояние, принимает действия и отдаёт News.
 *
 * ### Когда
 * Нужна часть логики со своим состоянием: поиск, корзина, вход. Наследник только передаёт части в конструктор.
 *
 * ### Как работает
 * Действия принимаются с любого потока и выполняются по порядку, без потерь. [Actor] запускает обработчик действия,
 * обработчик отдаёт поток Effect. Каждый Effect проходит [PreProcessor], затем [Reducer], затем [PostProcessor].
 *
 * Фича работает в scope, который передан в [start]. Отмена scope завершает фичу. Действия после отмены не
 * выполняются, о каждом пишется предупреждение в лог.
 *
 * Исключение в [Reducer] или процессоре не перехватывается и роняет приложение.
 *
 * ### Пример
 * ```
 * class SearchFeature(
 *     actor: SearchActor,
 * ) : Feature<SearchAction, SearchState, SearchEffect, SearchNews>(
 *     initialState = SearchState(),
 *     actor = actor,
 *     reducer = SearchReducer,
 *     postProcessor = SearchPostProcessor,
 * )
 * ```
 *
 * @param ACTION тип действий, `sealed interface` от [Action]
 * @param STATE тип состояния
 * @param EFFECT тип Effect: что произошло при обработке действия
 * @param NEWS тип News: сообщения наружу; наследник [News]
 * @param initialState состояние до первого Effect и до [restoreState]
 * @param actor обработчики действий
 * @param reducer вычисляет новое состояние по Effect
 * @param preProcessor реакции на Effect по состоянию до [reducer]; `null` — реакций нет
 * @param postProcessor реакции на Effect по состоянию после [reducer]; `null` — реакций нет
 * @param saver что сохранить на случай убийства процесса; `null` — состояние не сохраняется
 */
// abstract — чтобы у каждой фичи был свой именованный тип: DI, конструктор ViewModel, debug-сообщения.
@Suppress("AbstractClassCanBeConcreteClass")
@OptIn(StrataTestApi::class)
public abstract class Feature<ACTION : Action, STATE, EFFECT : Any, NEWS : News>(
    initialState: STATE,
    private val actor: Actor<ACTION, STATE, EFFECT>,
    private val reducer: Reducer<STATE, EFFECT>,
    private val preProcessor: PreProcessor<STATE, EFFECT, ACTION, NEWS>? = null,
    private val postProcessor: PostProcessor<STATE, EFFECT, ACTION, NEWS>? = null,
    private val saver: Saver<STATE, *>? = null,
) : FeatureHandle<ACTION, STATE>() {

    final override val state: StateFlow<STATE>

    /**
     * News фичи для одного получателя. News, отправленные до подписки, ждут в очереди. Два получателя разделят News
     * между собой: каждую получит только один.
     */
    public val news: Flow<NEWS>

    private val mutableState = MutableStateFlow(initialState)
    private val tasks = Channel<() -> Unit>(Channel.UNLIMITED)
    private val newsQueue = Channel<NEWS>(Channel.UNLIMITED)

    private var isStarted = false
    private lateinit var actionConsumer: (ACTION, STATE) -> Unit
    private lateinit var logger: StrataCoreLogger

    // state и news объявлены выше приватных полей (KT-CLASS-5), а строятся из них — присваиваются после
    // инициализации полей; один экземпляр на фичу, чтобы подписчики Compose не перезапускались.
    init {
        state = mutableState.asStateFlow()
        news = newsQueue.receiveAsFlow()
    }

    final override fun receive(action: ACTION) {
        val result = tasks.trySend { actionConsumer(action, mutableState.value) }
        if (result.isClosed) {
            logger.warn(message = "${this::class.simpleName}: accept после отмены scope — $action")
        }
    }

    /**
     * Запускает фичу. Действия, принятые до запуска, ждут в очереди и выполняются после него.
     *
     * @param scope где работают фича и её обработчики; его отмена завершает фичу
     * @param logger куда фича пишет предупреждения; по умолчанию — лог платформы: `Log.w` с тегом `Strata` на Android,
     * `System.err` на десктопе
     * @throws IllegalStateException если фича уже запущена
     */
    public fun start(scope: CoroutineScope, logger: StrataCoreLogger = createPlatformLogger()) {
        check(!isStarted) { "Фича уже запущена: ${this::class.simpleName}" }
        isStarted = true
        this.logger = logger
        actionConsumer = actor.createActionConsumer(scope, ::sendEffect)
        scope.launch { runTasks() }
            .invokeOnCompletion { tasks.close() }
    }

    /**
     * Кодирует текущее состояние для хранилища.
     *
     * @param R формат хранилища
     * @param encoder переводит сохраняемую модель в формат хранилища
     * @return закодированная модель; `null` — у фичи нет [Saver]
     */
    public fun <R : Any> saveState(encoder: StateEncoder<R>): R? {
        return saver?.encode(mutableState.value, encoder)
    }

    /**
     * Восстанавливает состояние из хранилища. Вызывается до [start]. Состояние не меняется, если сохранённого нет или
     * у фичи нет [Saver].
     *
     * @param decoder читает сохранённую модель из хранилища
     * @throws IllegalStateException если фича уже запущена
     */
    public fun restoreState(decoder: StateDecoder) {
        check(!isStarted) { "Восстановление после запуска: ${this::class.simpleName}" }
        val stateSaver = saver ?: return
        mutableState.value = stateSaver.decode(mutableState.value, decoder)
    }

    private fun sendEffect(effect: EFFECT) {
        tasks.trySend { applyEffect(effect) }
    }

    private suspend fun runTasks() {
        for (task in tasks) {
            task()
        }
    }

    private fun applyEffect(effect: EFFECT) {
        val stateBefore = mutableState.value
        val preReactions = preProcessor?.process(stateBefore, effect)
            .orEmpty()
        deliver(preReactions)
        val stateAfter = reducer.reduce(stateBefore, effect)
        mutableState.value = stateAfter
        val postReactions = postProcessor?.process(stateAfter, effect)
            .orEmpty()
        deliver(postReactions)
    }

    private fun deliver(reactions: List<Reaction<ACTION, NEWS>>) {
        for (reaction in reactions) {
            when (reaction) {
                is Reaction.Out -> newsQueue.trySend(reaction.news)
                is Reaction.Next -> send(reaction.action)
            }
        }
    }
}
