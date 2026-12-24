package io.github.nakulov.strata.core.processor

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.news.News

/**
 * Создаёт процессор, который называет только те Effect, на которые реагирует.
 *
 * ### Когда
 * Реакции умещаются в несколько строк в конструкторе фичи. Для процессора в своём файле есть [ReactionProcessor].
 *
 * ### Пример
 * ```
 * class SearchFeature(
 *     actor: SearchActor,
 * ) : Feature<SearchAction, SearchState, SearchEffect, SearchNews>(
 *     initialState = SearchState(),
 *     actor = actor,
 *     reducer = SearchReducer,
 *     postProcessor = createReactions {
 *         on<SearchEffect.Failed> { _, _ -> out(SearchNews.ShowError) }
 *     },
 * )
 * ```
 *
 * @param STATE тип состояния фичи
 * @param EFFECT тип Effect фичи
 * @param ACTION тип действий фичи
 * @param NEWS тип News фичи; наследник [News]
 * @param builderConsumer регистрирует реакции через [ReactionBuilder.on]
 * @return процессор для любого из двух параметров фичи: `preProcessor` или `postProcessor`
 * @throws IllegalArgumentException если на один класс Effect зарегистрированы две реакции
 */
public fun <STATE, EFFECT : Any, ACTION : Action, NEWS : News> createReactions(
    builderConsumer: ReactionBuilder<STATE, EFFECT, ACTION, NEWS>.() -> Unit,
): ReactionProcessor<STATE, EFFECT, ACTION, NEWS> {
    val processor = ReactionProcessor<STATE, EFFECT, ACTION, NEWS>()
    ReactionBuilder(processor).builderConsumer()
    return processor
}
