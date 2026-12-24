package io.github.nakulov.strata.core.processor

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.news.News
import kotlin.reflect.KClass

/**
 * Базовый класс процессора, который называет только те Effect, на которые реагирует.
 *
 * ### Когда
 * Процессору нужен свой файл, зависимости или приватные методы. Для короткого процессора прямо в конструкторе фичи есть
 * [createReactions].
 *
 * ### Как работает
 * Реакции регистрируются в `init` наследника через [on]. Effect без реакции пропускается. Подошли несколько реакций —
 * выполняются все, в порядке регистрации.
 *
 * Класс подходит и как [PreProcessor], и как [PostProcessor]. Состояние он получает то, которое даёт выбранный
 * параметр фичи: до или после [io.github.nakulov.strata.core.Reducer].
 *
 * Исключение внутри реакции не перехватывается и роняет приложение.
 *
 * ### Пример
 * ```
 * object SearchPostProcessor : ReactionProcessor<SearchState, SearchEffect, SearchAction, SearchNews>() {
 *
 *     init {
 *         on<SearchEffect.Found> { found, _ ->
 *             if (found.results.isEmpty()) {
 *                 out(SearchNews.ShowNothingFound)
 *             }
 *         }
 *         on<SearchEffect.Failed> { _, _ -> out(SearchNews.ShowError) }
 *     }
 * }
 * ```
 *
 * @param STATE тип состояния фичи
 * @param EFFECT тип Effect фичи
 * @param ACTION тип действий фичи
 * @param NEWS тип News фичи; наследник [News]
 */
public open class ReactionProcessor<STATE, EFFECT : Any, ACTION : Action, NEWS : News> :
    PreProcessor<STATE, EFFECT, ACTION, NEWS>,
    PostProcessor<STATE, EFFECT, ACTION, NEWS> {

    private val reactionConsumers =
        mutableMapOf<KClass<out EFFECT>, ReactionScope<ACTION, NEWS>.(EFFECT, STATE) -> Unit>()

    final override fun process(state: STATE, effect: EFFECT): List<Reaction<ACTION, NEWS>> {
        val reactions = mutableListOf<Reaction<ACTION, NEWS>>()
        val scope = ReactionScope<ACTION, NEWS> { reaction -> reactions += reaction }
        for (reactionConsumer in reactionConsumers.values) {
            scope.reactionConsumer(effect, state)
        }
        return reactions
    }

    /**
     * Регистрирует реакцию на Effect [E].
     *
     * ### Пример
     * ```
     * on<SearchEffect.Failed> { _, _ -> out(SearchNews.ShowError) }
     * ```
     *
     * @param E класс Effect; его наследники сюда попадают
     * @param reactionConsumer по Effect и состоянию вызывает команды [ReactionScope]; ни одной — реакции нет
     * @throws IllegalArgumentException если реакция для [E] уже есть
     */
    protected inline fun <reified E : EFFECT> on(
        noinline reactionConsumer: ReactionScope<ACTION, NEWS>.(E, STATE) -> Unit,
    ) {
        register(E::class, reactionConsumer) { effect -> effect as? E }
    }

    @PublishedApi
    internal fun <E : EFFECT> register(
        effectClass: KClass<E>,
        reactionConsumer: ReactionScope<ACTION, NEWS>.(E, STATE) -> Unit,
        castFunction: (EFFECT) -> E?,
    ) {
        require(effectClass !in reactionConsumers) { "Вторая реакция для ${effectClass.simpleName}" }
        reactionConsumers[effectClass] = { effect, state ->
            castFunction(effect)?.let { matchedEffect -> reactionConsumer(matchedEffect, state) }
        }
    }
}
