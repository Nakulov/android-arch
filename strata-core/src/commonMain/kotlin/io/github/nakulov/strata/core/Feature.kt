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
 * База фичи. Наследник только передаёт части в конструктор: `class SearchFeature(actor: SearchActor) :
 * Feature<…>(initialState = …, actor = actor, reducer = SearchReducer)` — все члены базы `final`.
 * Действия принимаются с любого потока, по порядку и без потерь; обработчики [Actor] запускаются в scope владельца;
 * каждый Effect проходит [PreProcessor] → [Reducer] → [PostProcessor] в одной корутине. Жизнь фичи — scope
 * владельца: [start] запускает, отмена scope завершает, после неё действия игнорируются с предупреждением в лог из [start].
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
     * News фичи — для одного получателя; News до подписки ждут в очереди.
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
     * Запускает фичу в scope владельца: экран — `viewModelScope`, тест — `backgroundScope`. Действия, принятые до
     * запуска, ждут в очереди. Повторный запуск — [IllegalStateException]. [logger] получает предупреждения фичи;
     * по умолчанию — лог платформы: Android `Log.w` с тегом `Strata`, десктоп `System.err`.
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
     * Кодирует состояние для сохранения владельцем; `null` — у фичи нет [Saver], сохранять нечего.
     */
    public fun <R : Any> saveState(encoder: StateEncoder<R>): R? {
        return saver?.encode(mutableState.value, encoder)
    }

    /**
     * Восстанавливает состояние до [start]; сохранённого нет или нет [Saver] — состояние не меняется.
     * После запуска — [IllegalStateException].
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
